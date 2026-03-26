package com.automation.restassured.utils;

import com.automation.restassured.enums.Message;
import com.automation.restassured.exceptions.FrameworkError;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static java.text.MessageFormat.format;


@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorHandler {

    public static void throwError(final Message message, final Object... args){
        throw new FrameworkError(format(message.getMessageText(), args));
    }
}
