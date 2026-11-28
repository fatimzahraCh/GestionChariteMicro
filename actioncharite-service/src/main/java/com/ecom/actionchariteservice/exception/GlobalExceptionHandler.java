//package com.ecom.actionchariteservice.exception;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    public ResponseEntity> handleNotFound(RessourceIntrouvableException ex) {
//        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
//    }
//
//    public ResponseEntity> handleBadRequest(IllegalArgumentException ex) {
//        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
//    }
//
//    public ResponseEntity> handleValidation(MethodArgumentNotValidException ex) {
//        String message = ex.getBindingResult().getFieldErrors().stream()
//                .map(err -> err.getField() + " : " + err.getDefaultMessage())
//                .findFirst()
//                .orElse("Donnees d'entree invalides");
//        return buildResponse(HttpStatus.BAD_REQUEST, message);
//    }
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity> handleGeneric(Exception ex) {
//        String detail = ex.getMessage() != null ? ex.getMessage() : "Erreur interne du serveur";
//        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, detail);
//    }
//
//    private ResponseEntity> buildResponse(HttpStatus status, String message) {
//        Map<String, Object> body = new HashMap<>();
//        body.put("timestamp", LocalDateTime.now().toString());
//        body.put("status", status.value());
//        body.put("error", status.getReasonPhrase());
//        body.put("message", message);
//        return ResponseEntity.status(status).body(body);
//    }
//}
