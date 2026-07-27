package kr.ac.knue.performance.common.api;

import kr.ac.knue.performance.common.application.ResourceNotFoundException;
import kr.ac.knue.performance.common.domain.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException ex, HttpServletRequest req) { return ResponseEntity.badRequest().body(ApiResponse.error("VALIDATION_ERROR", "필수 입력값을 확인하세요.", rid(req))); }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiResponse<Void>> illegal(IllegalArgumentException ex, HttpServletRequest req) { return ResponseEntity.badRequest().body(ApiResponse.error("VALIDATION_ERROR", ex.getMessage(), rid(req))); }
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> notFound(ResourceNotFoundException ex, HttpServletRequest req) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("NOT_FOUND", ex.getMessage(), rid(req))); }
    private String rid(HttpServletRequest req) { String id=req.getHeader("X-Request-Id"); return id==null||id.isBlank()?"generated":id; }
}
