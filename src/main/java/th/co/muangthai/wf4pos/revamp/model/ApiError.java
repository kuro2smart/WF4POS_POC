package th.co.muangthai.wf4pos.revamp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
public final class ApiError { // Use final for immutability (SonarQube)

    @JsonProperty("status_code") // Use JsonProperty for SerializedName replacement
    private final String statusCode;

    @JsonProperty("error")
    private final ErrorForm error;

    @JsonProperty("created_at")
    // Note: 'Z' is for UTC. Change timezone to "Asia/Bangkok" if needed
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private final String created;

    public ApiError(final String statusCode, final ErrorForm error) {
        this.statusCode = statusCode;
        this.error = error;
        // Use UTC for standard API response time
        this.created = LocalDateTime.now(ZoneId.of("UTC")).toString();
    }
}
