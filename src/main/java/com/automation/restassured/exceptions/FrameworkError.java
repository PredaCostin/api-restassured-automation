package com.automation.restassured.exceptions;

public class FrameworkError extends Error{
    /**
     * Framework error with only message.
     *
     * @param message Error message
     */

    public FrameworkError(final String message){
        super(message);
    }

    /**
     * Framework Error with message and cause.
     *
     * @param message Error message
     * @param cause Error cause
     */

    public FrameworkError(final String message, final Throwable cause){
        super(message, cause);
    }
}
