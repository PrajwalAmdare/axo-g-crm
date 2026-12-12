package com.axog.crm.exception;

import com.axog.crm.dto.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler for ALL REST API endpoints (/api/**).
 * Converts exceptions to consistent {@link ApiResponse} JSON format
 * so the Flutter mobile app always gets predictable error responses.
 *
 * NOTE: This does NOT intercept admin JSP controllers — those use
 * server-side rendering with their own error pages.
 */
@RestControllerAdvice(basePackages = "com.axog.crm.controller.api")
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        // ── 400: Validation errors (@Valid) ───────────────────────────────────
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<?>> handleValidation(
                        MethodArgumentNotValidException ex) {

                Map<String, String> fieldErrors = new LinkedHashMap<>();

                for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
                        fieldErrors.put(fe.getField(), fe.getDefaultMessage());
                }

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.fail("Validation failed", fieldErrors));
        }

        // ── 400: Constraint violations ───────────────────────────────────────
        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ApiResponse<?>> handleConstraint(
                        ConstraintViolationException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        // ── 400: Bad request body / malformed JSON ───────────────────────────
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ApiResponse<?>> handleUnreadable(
                        HttpMessageNotReadableException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(
                                                "Invalid request body. Please check JSON format."));
        }

        // ── 400: Missing request parameter ──────────────────────────────────
        @ExceptionHandler(MissingServletRequestParameterException.class)
        public ResponseEntity<ApiResponse<?>> handleMissingParam(
                        MissingServletRequestParameterException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(
                                                "Missing parameter: " + ex.getParameterName()));
        }

        // ── 400: Type mismatch (e.g. string where number expected) ──────────
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ApiResponse<?>> handleTypeMismatch(
                        MethodArgumentTypeMismatchException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(
                                                "Invalid value for parameter '" + ex.getName()
                                                                + "': " + ex.getValue()));
        }

        // ── 400: Custom BadRequestException ──────────────────────────────────
        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ApiResponse<?>> handleBadRequest(
                        BadRequestException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        // ── 401: Unauthorized ────────────────────────────────────────────────
        @ExceptionHandler(UnauthorizedException.class)
        public ResponseEntity<ApiResponse<?>> handleUnauthorized(
                        UnauthorizedException ex) {

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        // ── 423: Excel Export Security 30-Min Lock ──────────────────────────
        @ExceptionHandler(ExportLockedException.class)
        public ResponseEntity<ApiResponse<?>> handleExportLocked(
                        ExportLockedException ex) {

                return ResponseEntity
                                .status(HttpStatus.LOCKED)
                                .body(ApiResponse.error(ex.getMessage(), ex.getRequestData()));
        }

        // ── 403: Forbidden ───────────────────────────────────────────────────
        @ExceptionHandler(ForbiddenException.class)
        public ResponseEntity<ApiResponse<?>> handleForbidden(
                        ForbiddenException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        // ── 403: Spring Security access denied ───────────────────────────────
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<?>> handleAccessDenied(
                        AccessDeniedException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(
                                                "Access denied. You don't have permission."));
        }

        // ── 404: Resource not found ──────────────────────────────────────────
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleNotFound(
                        ResourceNotFoundException ex) {

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        // ── 405: Method not allowed ──────────────────────────────────────────
        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ApiResponse<?>> handleMethodNotAllowed(
                        HttpRequestMethodNotSupportedException ex) {

                return ResponseEntity
                                .status(HttpStatus.METHOD_NOT_ALLOWED)
                                .body(ApiResponse.error(
                                                "Method '" + ex.getMethod() + "' not supported."));
        }

        // ── 500: Catch-all for unhandled exceptions ──────────────────────────
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<?>> handleAll(
                        Exception ex, HttpServletRequest request) {

                log.error("[API Error] {} {} → {}",
                                request.getMethod(),
                                request.getRequestURI(),
                                ex.getMessage(), ex);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(
                                                "Something went wrong. Please try again later."));
        }
}
