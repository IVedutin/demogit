package vedutin.dev.reservation_system.web;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {
    private final static Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleException(
            Exception e
    ){
        log.error("handle exception", e);

        var errorDto = new ErrorResponseDto("Internal server error", e.getMessage(), LocalDateTime.now());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorDto);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleEntityNotFound(
            EntityNotFoundException e
    ){
        log.error("handle entityNotFound exception", e);
        var errorDto = new ErrorResponseDto("entity not found", e.getMessage(), LocalDateTime.now());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorDto);
    }

    @ExceptionHandler(exception = {IllegalArgumentException.class,IllegalStateException.class,MethodArgumentNotValidException.class })
    public ResponseEntity<ErrorResponseDto> handleBadRequest(
            Exception e
    ){
        log.error("handle badRequest exception", e);
        var errorDto = new ErrorResponseDto("bad request", e.getMessage(), LocalDateTime.now());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorDto);
    }

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<ErrorResponseDto> handleArgumentNotValid(MethodArgumentNotValidException e){
//        log.error("handle argument not valid");
//        var errorDto = new ErrorResponseDto("arguments is not valid", e.getLocalizedMessage(), LocalDateTime.now());
//        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorDto);
//    }
}
