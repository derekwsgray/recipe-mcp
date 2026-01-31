package com.paprika.mcp.client;

public class PaprikaAuthException extends RuntimeException {

  public PaprikaAuthException(String message) {
    super(message);
  }

  public PaprikaAuthException(String message, Throwable cause) {
    super(message, cause);
  }
}
