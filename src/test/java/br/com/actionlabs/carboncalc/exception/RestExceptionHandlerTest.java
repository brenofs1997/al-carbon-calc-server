package br.com.actionlabs.carboncalc.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RestExceptionHandlerTest {

    @InjectMocks
    private RestExceptionHandler restExceptionHandler;

    @Test
    @DisplayName("Should handle IllegalArgumentException and return 400 Bad Request")
    void shouldHandleIllegalArgumentException() {
        IllegalArgumentException exception = new IllegalArgumentException("recyclePercentage must be a double between 0 and 1.0");

        ResponseEntity<ExceptionDetails> response = restExceptionHandler.handlerException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ExceptionDetails body = response.getBody();
        assertNotNull(body);
        assertEquals("recyclePercentage must be a double between 0 and 1.0", body.message());
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.status());
        assertEquals(IllegalArgumentException.class.getName(), body.exception());
        assertNotNull(body.timestamp());
    }

    @Test
    @DisplayName("Should handle RuntimeException and return 404 Not Found")
    void shouldHandleRuntimeException() {
        RuntimeException exception = new RuntimeException("Calculation not found: 12345");

        ResponseEntity<ExceptionDetails> response = restExceptionHandler.handlerException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ExceptionDetails body = response.getBody();
        assertNotNull(body);
        assertEquals("Calculation not found: 12345", body.message());
        assertEquals(HttpStatus.NOT_FOUND.value(), body.status());
        assertEquals(RuntimeException.class.getName(), body.exception());
        assertNotNull(body.timestamp());
    }

    @Test
    @DisplayName("Should handle generic Exception, mask message, and return 500 Internal Server Error")
    void shouldHandleGenericException() {
        Exception exception = new Exception("Connection timeout to replica set");

        ResponseEntity<ExceptionDetails> response = restExceptionHandler.handlerException(exception);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        ExceptionDetails body = response.getBody();
        assertNotNull(body);

        assertEquals("An unexpected internal error occurred on the server.", body.message());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.status());
        assertEquals(Exception.class.getName(), body.exception());
        assertNotNull(body.timestamp());
    }
}