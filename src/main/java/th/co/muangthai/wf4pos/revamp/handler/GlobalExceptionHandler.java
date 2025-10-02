package th.co.muangthai.wf4pos.revamp.handler;

import jakarta.servlet.ServletException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import th.co.muangthai.wf4pos.revamp.exception.AccessTokenException;
import th.co.muangthai.wf4pos.revamp.model.ApiError;
import th.co.muangthai.wf4pos.revamp.model.ErrorForm;

@ControllerAdvice
public final class GlobalExceptionHandler {

    @ExceptionHandler(AccessTokenException.class)
    public ResponseEntity<ApiError> handleAccessTokenException(final AccessTokenException ex) {
        final ErrorForm errorForm = new ErrorForm();
        errorForm.setMessage(ex.getMessage());
        final ApiError apiError = new ApiError(String.valueOf(HttpStatus.UNAUTHORIZED.value()), errorForm);
        return new ResponseEntity<>(apiError, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationExceptions(final MethodArgumentNotValidException ex) {
        final ErrorForm errorForm = new ErrorForm();
        // Extract the first error for simplicity
        errorForm.setMessage("Validation Failed: " + ex.getBindingResult().getFieldError().getDefaultMessage());
        errorForm.setField(ex.getBindingResult().getFieldError().getField());

        final ApiError apiError = new ApiError(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorForm);
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    // Catch-all for any uncaught RuntimeException (SonarQube: Don't catch generic Exception)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> handleGenericRuntimeException(final RuntimeException ex) {
        final ErrorForm errorForm = new ErrorForm();
        errorForm.setMessage("Internal Server Error: " + ex.getMessage());
        final ApiError apiError = new ApiError(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorForm);
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ServletException.class)
    public ResponseEntity<ApiError> handleGenericServletException(final ServletException ex) {
        final ErrorForm errorForm = new ErrorForm();
        errorForm.setMessage("Internal Server Error: " + ex.getMessage());
        final ApiError apiError = new ApiError(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorForm);
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}