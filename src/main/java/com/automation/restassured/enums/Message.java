package com.automation.restassured.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Message {
    RESPONSE_SCHEMA_NOT_MATCHING("Schema validation assert failure..."),
    NO_BODY_TO_PARSE("No body to parse as JsonPath..."),
    INVALID_HEADER_KEY("No such key {0} found...");

    private final String messageText;
}
