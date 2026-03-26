package com.automation.restassured.enums;

import lombok.Getter;

@Getter
public enum RequestMethod {
    /**
     * Delete request method.
     */
    DELETE,
    /**
     * Get request method.
     */
    GET,
    /**
     * Head request method.
     */
    HEAD,
    /**
     * Options request method.
     */
    OPTIONS,
    /**
     * Path request method.
     */
    PATH,
    /**
     * Post request method.
     */
    POST,
    /**
     * Put request method.
     */
    PUT,
    /**
     * Trace request method.
     */
    TRACE
}

/**
 * Enum-ul listează toate metodele HTTP suportate:
 *
 * GET
 *
 * POST
 *
 * PUT
 *
 * PATCH
 *
 * DELETE
 *
 * Prin folosirea unui enum, testele și framework-ul folosesc valori controlate.
 */
