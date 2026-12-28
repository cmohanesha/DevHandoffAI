package com.devhandoff.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.net.http.*;
import java.util.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GroqClientTest {

private static final String VALID_PAYLOAD = """
    {
      "choices": [
        {
          "message": {
            "content": "{\\"checklist\\":[\\"Review code\\",\\"Write tests\\",\\"Deploy to staging\\"]}"
          }
        }
      ]
    }
    """;

    private static final String INVALID_CHECKLIST_NOT_ARRAY = """
        {"choices":[{"message":{"content":"{\"checklist\":\"not-an-array\"}"}}]}
        """;

    private static final String INVALID_CHECKLIST_EMPTY = """
        {"choices":[{"message":{"content":"{\"checklist\":[]}"}}]}
        """;

    private static final String INVALID_CHECKLIST_TOO_MANY = """
        {"choices":[{"message":{"content":"{\"checklist\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\",\"i\",\"j\",\"k\"]}"}}]}
        """;

    private static final String INVALID_ITEM_NON_TEXTUAL = """
        {"choices":[{"message":{"content":"{\"checklist\":[\"valid\",123]}\"}}]}
        """;

    private static final String INVALID_ITEM_BLANK = """
        {"choices":[{"message":{"content":"{\"checklist\":[\"valid\",\"   \"]}"}}]}
        """;

    private static final String MALFORMED_JSON = "not-json-at-all";

    private GroqClient clientWithEnv(String apiKey, String model) {
        return new GroqClient(mock(HttpClient.class)) {
            @Override
            protected String getEnv(String key) {
                if ("GROQ_API_KEY".equals(key)) return apiKey;
                if ("GROQ_MODEL".equals(key)) return model;
                return null;
            }
        };
    }

    @Test void missingApiKeyReturns503() {
        GroqClient c = clientWithEnv(null, null);
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void blankApiKeyReturns503() {
        GroqClient c = clientWithEnv("   ", null);
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void rateLimit429Returns429() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(429);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, ex.getStatusCode());
    }

    @Test void serverError500Returns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(500);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
        assertEquals(HttpStatus.BAD_GATEWAY, ex.getStatusCode());
    }

    @Test void validResponseReturnsChecklist() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(VALID_PAYLOAD);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        List<String> result = c.generate("prompt");
        assertEquals(3, result.size());
        assertEquals("Review code", result.get(0));
        assertEquals("Write tests", result.get(1));
        assertEquals("Deploy to staging", result.get(2));
    }

    @Test void checklistNotArrayReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(INVALID_CHECKLIST_NOT_ARRAY);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void checklistEmptyReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(INVALID_CHECKLIST_EMPTY);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void checklistTooManyItemsReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(INVALID_CHECKLIST_TOO_MANY);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void nonTextualItemReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(INVALID_ITEM_NON_TEXTUAL);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void blankItemReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(INVALID_ITEM_BLANK);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void malformedJsonReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> res = mock(HttpResponse.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(res);
        when(res.statusCode()).thenReturn(200);
        when(res.body()).thenReturn(MALFORMED_JSON);
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }

    @Test void httpSendExceptionReturns502() throws Exception {
        HttpClient http = mock(HttpClient.class);
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("connection failed"));
        GroqClient c = new GroqClient(http) {
            @Override protected String getEnv(String key) { return "secret-key"; }
        };
        assertThrows(ResponseStatusException.class, () -> c.generate("prompt"));
    }
}