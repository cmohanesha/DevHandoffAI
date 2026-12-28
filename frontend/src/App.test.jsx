import React from 'react';
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, waitFor, within, cleanup } from '@testing-library/react';
import App from './App';
import { api } from './api';

vi.mock('./api', () => ({ api: vi.fn() }));

const handover = {
  id: 1, projectName: 'Customer Portal', title: 'Login API',
  description: 'JWT authentication', status: 'IN_PROGRESS',
  pendingWork: 'Integration tests', knownIssues: 'Token expiry', checklist: []
};

beforeEach(() => {
  vi.clearAllMocks();
  api.mockImplementation(async path => {
    if (path === '/handovers') return [handover];
    if (path === '/handovers/1') return handover;
    throw new Error(`Unexpected request: ${path}`);
  });
});
afterEach(() => cleanup());

async function loaded() {
  render(<App />);
  await screen.findByText(/Customer Portal: Login API/);
}

describe('DevHandoff AI frontend', () => {
  it('loads and displays handovers', async () => {
    await loaded();
    expect(screen.getByText(/Handovers \(1\)/)).toBeTruthy();
    expect(api).toHaveBeenCalledWith('/handovers');
  });

  it('validates required fields before submission', async () => {
    await loaded();
    const form = screen.getByRole('button', { name: /Save handover/i }).closest('form');
    fireEvent.submit(form);
    // Native HTML required validation is browser-owned; assert required controls exist.
    expect(screen.getByLabelText('Project Name').required).toBe(true);
    expect(screen.getByLabelText('Title').required).toBe(true);
    expect(screen.getByLabelText('Description').required).toBe(true);
  });

  it('creates a handover using POST', async () => {
    api.mockImplementation(async (path, options) => {
      if (path === '/handovers' && options?.method === 'POST') return handover;
      if (path === '/handovers') return [handover];
      if (path === '/handovers/1') return handover;
      throw new Error(path);
    });
    await loaded();
    fireEvent.change(screen.getByLabelText('Project Name'), { target: { value: 'Customer Portal' } });
    fireEvent.change(screen.getByLabelText('Title'), { target: { value: 'Login API' } });
    fireEvent.change(screen.getByLabelText('Description'), { target: { value: 'JWT authentication' } });
    fireEvent.click(screen.getByRole('button', { name: /Save handover/i }));
    await waitFor(() => expect(api).toHaveBeenCalledWith('/handovers', expect.objectContaining({ method: 'POST' })));
    const call = api.mock.calls.find(([path, opts]) => path === '/handovers' && opts?.method === 'POST');
    expect(JSON.parse(call[1].body).title).toBe('Login API');
  });

  it('views and edits an existing handover', async () => {
    api.mockImplementation(async (path, options) => {
      if (path === '/handovers/1' && options?.method === 'PUT') return { ...handover, title: 'Updated API' };
      if (path === '/handovers') return [handover];
      if (path === '/handovers/1') return handover;
      throw new Error(path);
    });
    await loaded();
    fireEvent.click(screen.getByRole('button', { name: 'View' }));
    expect(await screen.findByText('Login API: checklist')).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Edit' }));
    fireEvent.change(screen.getByLabelText('Title'), { target: { value: 'Updated API' } });
    fireEvent.click(screen.getByRole('button', { name: /Save handover/i }));
    await waitFor(() => expect(api).toHaveBeenCalledWith('/handovers/1', expect.objectContaining({ method: 'PUT' })));
  });

  it('deletes a handover', async () => {
    api.mockImplementation(async (path, options) => {
      if (path === '/handovers/1' && options?.method === 'DELETE') return null;
      if (path === '/handovers') return [handover];
      throw new Error(path);
    });
    await loaded();
    fireEvent.click(screen.getByRole('button', { name: 'Delete' }));
    await waitFor(() => expect(api).toHaveBeenCalledWith('/handovers/1', { method: 'DELETE' }));
  });

  it('generates a Groq checklist and renders its items', async () => {
    const withItems = { ...handover, checklist: [{ id: 10, text: 'Review code', done: false }] };
    let generated = false;
    api.mockImplementation(async (path, options) => {
      if (path === '/handovers/1/generate-checklist' && options?.method === 'POST') {
        generated = true; return withItems.checklist;
      }
      if (path === '/handovers/1') return generated ? withItems : handover;
      if (path === '/handovers') return [handover];
      throw new Error(path);
    });
    await loaded();
    fireEvent.click(screen.getByRole('button', { name: 'View' }));
    await screen.findByText('Login API: checklist');
    fireEvent.click(screen.getByRole('button', { name: /Generate AI checklist/i }));
    expect(await screen.findByText('Review code')).toBeTruthy();
    expect(api).toHaveBeenCalledWith('/handovers/1/generate-checklist', { method: 'POST' });
  });

  it('updates a checklist item using PATCH', async () => {
    const withItems = { ...handover, checklist: [{ id: 10, text: 'Write tests', done: false }] };
    api.mockImplementation(async (path, options) => {
      if (path === '/checklist-items/10' && options?.method === 'PATCH') return { id: 10, text: 'Write tests', done: true };
      if (path === '/handovers/1') return withItems;
      if (path === '/handovers') return [handover];
      throw new Error(path);
    });
    await loaded();
    fireEvent.click(screen.getByRole('button', { name: 'View' }));
    const checkbox = await screen.findByRole('checkbox', { name: 'Write tests' });
    fireEvent.click(checkbox);
    await waitFor(() => expect(api).toHaveBeenCalledWith('/checklist-items/10', {
      method: 'PATCH', body: JSON.stringify({ done: true })
    }));
  });

  it('shows backend error when Groq generation fails with 503', async () => {
    api.mockImplementation(async (path, options) => {
      if (path === '/handovers/1/generate-checklist' && options?.method === 'POST')
        throw new Error('Set GROQ_API_KEY in backend environment');
      if (path === '/handovers/1') return handover;
      if (path === '/handovers') return [handover];
      throw new Error(path);
    });
    await loaded();
    fireEvent.click(screen.getByRole('button', { name: 'View' }));
    await screen.findByText('Login API: checklist');
    fireEvent.click(screen.getByRole('button', { name: /Generate AI checklist/i }));
    expect(await screen.findByRole('alert')).toHaveProperty('textContent', 'Set GROQ_API_KEY in backend environment');
  });

  it('shows initial loading failure', async () => {
    api.mockRejectedValue(new Error('Backend unavailable'));
    render(<App />);
    expect(await screen.findByRole('alert')).toHaveProperty('textContent', 'Backend unavailable');
  });
});
