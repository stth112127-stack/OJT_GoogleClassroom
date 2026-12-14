package com.spring.controller;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Turns any unhandled exception into the "error" view instead of a stack trace.
 * The full exception is still written to the server log.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER =
            Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception exception) {
        LOGGER.log(Level.SEVERE, "Unhandled exception", exception);

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject(
                "errorMessage",
                "Something went wrong. Please try again.");
        return modelAndView;
    }
}
