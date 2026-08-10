package com.bank.frauddetection.exception;

import com.bank.frauddetection.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<ErrorResponse>
    handleCardNotFound(CardNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(404)
                                .error("Card Not Found")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse>
    handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(404)
                                .error("User Not Found")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(CardBlockedException.class)
    public ResponseEntity<ErrorResponse>
    handleCardBlocked(CardBlockedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(403)
                                .error("Card Blocked")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(InsufficientCreditException.class)
    public ResponseEntity<ErrorResponse>
    handleCreditException(InsufficientCreditException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(400)
                                .error("Insufficient Credit")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        ErrorResponse.builder()
                                .timestamp(
                                        LocalDateTime.now()
                                )
                                .status(409)
                                .error(
                                        "Email Already Exists"
                                )
                                .message(
                                        ex.getMessage()
                                )
                                .build()
                );
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(
                ErrorResponse.builder()
                        .timestamp(
                                LocalDateTime.now()
                        )
                        .status(401)
                        .error(
                                "Invalid Credentials")
                        .message(
                                ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex){
        // Authorization failure, not authentication: the body already said 403, the
        // HTTP status now agrees.
        return ResponseEntity.status(
                HttpStatus.FORBIDDEN
        ).body(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(403)
                        .error("Access Denied")
                        .message(ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(CardLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleCardLimitExceeded(CardLimitExceededException ex) {

        return ResponseEntity.status(
                        HttpStatus.BAD_REQUEST)
                .body(
                        ErrorResponse.builder()
                                .timestamp(
                                        LocalDateTime.now())
                                .status(400)
                                .error(
                                        "Card Limit Exceeded")
                                .message(
                                        ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(AdminAccessConflictException.class)
    public ResponseEntity<ErrorResponse>
    handleAdminAccessConflict(AdminAccessConflictException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(409)
                                .error("Admin Access Conflict")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(InvalidAdminOperationException.class)
    public ResponseEntity<ErrorResponse>
    handleInvalidAdminOperation(InvalidAdminOperationException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(400)
                                .error("Invalid Admin Operation")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErrorResponse>
    handleForbiddenOperation(ForbiddenOperationException ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(403)
                                .error("Forbidden")
                                .message(ex.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorResponse>
    handleSpringAccessDenied(
            org.springframework.security.access.AccessDeniedException ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(403)
                                .error("Access Denied")
                                .message("You do not have permission to perform this action")
                                .build()
                );
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse>
    handleValidation(
            org.springframework.web.bind.MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(
                        ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(400)
                                .error("Validation Failed")
                                .message(message)
                                .build()
                );
    }

    @ExceptionHandler(FraudAlertNotFoundException.class)
    public ResponseEntity<ErrorResponse>
    handleFraudAlertNotFound(
            FraudAlertNotFoundException ex) {

        return ResponseEntity.status(
                        HttpStatus.NOT_FOUND)
                .body(
                        ErrorResponse.builder()
                                .timestamp(
                                        LocalDateTime.now())
                                .status(404)
                                .error(
                                        "Fraud Alert Not Found")
                                .message(
                                        ex.getMessage())
                                .build()
                );
    }
}