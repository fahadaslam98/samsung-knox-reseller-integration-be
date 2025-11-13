package com.org.knox.knox.exception;

/**
 * Custom exception types for Samsung Knox upstream errors so our GlobalExceptionHandler
 * can map them to unified ApiError responses with appropriate HTTP status.
 */
public class KnoxExceptions {
    private KnoxExceptions() {}

    public static class KnoxUnauthorizedException extends RuntimeException {
        public KnoxUnauthorizedException(String message) { super(message); }
    }

    public static class KnoxForbiddenException extends RuntimeException {
        public KnoxForbiddenException(String message) { super(message); }
    }

    public static class KnoxRateLimitException extends RuntimeException {
        private final int retryAfterSeconds;
        public KnoxRateLimitException(String message, int retryAfterSeconds) {
            super(message);
            this.retryAfterSeconds = retryAfterSeconds;
        }
        public int getRetryAfterSeconds() { return retryAfterSeconds; }
    }

    public static class KnoxUpstreamException extends RuntimeException {
        private final int status;
        public KnoxUpstreamException(int status, String message) {
            super(message);
            this.status = status;
        }
        public int getStatus() { return status; }
    }
}
