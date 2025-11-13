package com.org.knox.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Standard API error envelope used by the global exception handler so
 * all error responses share the same structure.
 */
@Schema(description = "Standard API error envelope")
public class ApiError {

    @Schema(description = "Indicates if the request was successful", example = "false")
    private final boolean success = false;

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Application-specific error code (optional)", example = "VALIDATION_ERROR")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorCode;

    @Schema(description = "Human-friendly message summarizing the error")
    private String message;

    @Schema(description = "List of detailed errors (e.g., field validation messages)")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> details;

    @Schema(description = "Request path that produced the error", example = "/api/upload/csv")
    private String path;

    @Schema(description = "Server-side timestamp of the response in ISO-8601")
    private OffsetDateTime timestamp;

    @Schema(description = "Correlation/trace id if available")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String traceId;

    public ApiError() {}

    public ApiError(int status, String errorCode, String message, List<String> details, String path, OffsetDateTime timestamp, String traceId) {
        this.status = status;
        this.errorCode = errorCode;
        this.message = message;
        this.details = details;
        this.path = path;
        this.timestamp = timestamp;
        this.traceId = traceId;
    }

    public static ApiError of(int status, String errorCode, String message, List<String> details, String path, String traceId) {
        return new ApiError(status, errorCode, message, details, path, OffsetDateTime.now(), traceId);
    }

    public boolean isSuccess() { return success; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
}
