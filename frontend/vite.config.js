import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],

  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },

  test: {
    environment: 'jsdom',

    coverage: {
      provider: 'v8',

      reporter: ['text', 'html', 'lcov'],

      include: ['src/**/*.{js,jsx}'],

      exclude: [
        'src/**/*.test.{js,jsx}',
        'src/main.jsx'
      ],

      thresholds: {
        lines: 86,
        statements: 86,
        functions: 86,
        branches: 86
      }
    }
  }
});
