package com.example.weeklytest.client.net;

public class ApiException extends RuntimeException {
  private final int httpStatus;

  public ApiException(String message, int httpStatus) {
    super(message);
    this.httpStatus = httpStatus;
  }

  public int getHttpStatus() {
    return httpStatus;
  }
}

