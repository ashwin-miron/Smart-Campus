package com.smartcampus.model;

/**
 * Uniform error payload returned by all exception mappers.
 * Keeps the API response consistent and avoids leaking raw stack traces.
 */
public class ApiError {

    private String message;
    private int statusCode;
    private String moreInfo;

    public ApiError() {}

    public ApiError(String message, int statusCode, String moreInfo) {
        this.message = message;
        this.statusCode = statusCode;
        this.moreInfo = moreInfo;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }

    public String getMoreInfo() { return moreInfo; }
    public void setMoreInfo(String moreInfo) { this.moreInfo = moreInfo; }
}
