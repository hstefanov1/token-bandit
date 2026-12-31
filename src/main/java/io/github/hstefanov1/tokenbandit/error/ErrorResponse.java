package io.github.hstefanov1.tokenbandit.error;

public record ErrorResponse(int status, String message, String detail) {
}
