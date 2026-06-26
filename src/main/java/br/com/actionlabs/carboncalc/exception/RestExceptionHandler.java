package br.com.actionlabs.carboncalc.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;

@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ExceptionDetails> handlerException(IllegalArgumentException e){
        ExceptionDetails details = new ExceptionDetails(
            e.getMessage(),
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            e.getClass().getName()
        );

        return  new ResponseEntity<>(details,HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ExceptionDetails> handlerException(RuntimeException e){

        ExceptionDetails details = new ExceptionDetails(
                e.getMessage(),
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                e.getClass().getName()
        );

        return  new ResponseEntity<>(details,HttpStatus.NOT_FOUND );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDetails> handlerException(Exception e){
        String message = "An unexpected internal error occurred on the server.";
        ExceptionDetails details = new ExceptionDetails(
                message,
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                e.getClass().getName()
        );

        return  new ResponseEntity<>(details,HttpStatus.INTERNAL_SERVER_ERROR );
    }

}
