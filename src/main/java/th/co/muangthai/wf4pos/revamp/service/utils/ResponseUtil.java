package th.co.muangthai.wf4pos.revamp.service.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import th.co.muangthai.wf4pos.revamp.model.ApiError;
import th.co.muangthai.wf4pos.revamp.model.ErrorForm;

import java.io.IOException;

public final class ResponseUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ResponseUtil() {
        // Private constructor for utility class
    }

    public static void writeErrorResponse(final HttpServletResponse response, final HttpStatus status, final String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        final ErrorForm errorForm = new ErrorForm();
        errorForm.setMessage(message);

        // ใช้ ApiError Form ของคุณ
        final ApiError apiError = new ApiError(String.valueOf(status.value()), errorForm);

        // แปลง ApiError เป็น JSON และเขียนลงใน Response Stream
        final String jsonError = MAPPER.writeValueAsString(apiError);
        response.getWriter().write(jsonError);
        response.getWriter().flush();
    }
}
