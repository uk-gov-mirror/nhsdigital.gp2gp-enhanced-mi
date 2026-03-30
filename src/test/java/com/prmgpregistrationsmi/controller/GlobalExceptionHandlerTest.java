package com.prmgpregistrationsmi.controller;

import com.prmgpregistrationsmi.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.exc.MismatchedInputException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler globalExceptionHandler;


    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void databindExceptionHandlerShouldReturnApiError() {
        // MismatchedInputException is a subclass of DatabindException, so we can use it to test the databindExceptionHandler
        MismatchedInputException mismatchedInputException =
                MismatchedInputException.from(null, String.class, "Json mapping exception message for test");

        ResponseEntity<ApiError> responseEntity =
                globalExceptionHandler.databindExceptionHandler(mismatchedInputException);
        ApiError actualApiError = responseEntity.getBody();

        ApiError expectedApiError = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON",
                "Json mapping exception message for test");

        assertEquals(expectedApiError, actualApiError);
    }

    @Test
    void streamReadExceptionHandlerShouldReturnApiError() {
        StreamReadException ex = new StreamReadException(null, "Json Parse exception message for test");
        ResponseEntity<ApiError> responseEntity = globalExceptionHandler.streamReadExceptionHandler(ex);
        ApiError actualApiError = responseEntity.getBody();

        ApiError expectedApiError = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON",
                "Unable to parse JSON");

        assertEquals(expectedApiError, actualApiError);
    }
}
