package com.matin.api_spring_tomcat.config;

public class GlobalException extends RuntimeException {

    private int code;

    public GlobalException(int code, String message) {
        super(message);
        this.code = code;
    }

    public GlobalException(int code, Throwable cause) {
        super(cause);
        this.code = code;
    }

    public GlobalException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
