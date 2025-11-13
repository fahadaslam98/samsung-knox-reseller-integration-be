package com.org.knox.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

/**
 * Standard API success envelope used across all controllers.
 * Frontend can reliably expect this wrapper for successful responses.
 */
@Schema(description = "Standard API success envelope")
public class ApiResponse<T> {

    @Schema(description = "Indicates if the request was successful", example = "true")
    private final boolean success = true;

    @Schema(description = "Actual payload; type varies by endpoint")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    @Schema(description = "Human-friendly message (optional)")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String message;

    @Schema(description = "Request path", example = "/api/upload/csv")
    private String path;

    @Schema(description = "Server-side timestamp of the response in ISO-8601")
    private OffsetDateTime timestamp;

    @Schema(description = "Correlation/trace id if available (e.g., from tracing)" )
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String traceId;

    public ApiResponse() {}

    public ApiResponse(T data, String message, String path, OffsetDateTime timestamp, String traceId) {
        this.data = data;
        this.message = message;
        this.path = path;
        this.timestamp = timestamp;
        this.traceId = traceId;
    }

    public static <T> ApiResponse<T> of(T data, String message, String path, String traceId) {
        return new ApiResponse<>(data, message, path, OffsetDateTime.now(), traceId);
    }

    public static <T> ApiResponse<T> of(T data, String path) {
        return of(data, null, path, null);
    }

    public boolean isSuccess() { return success; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
}
