package com.example.demo.validator;

import com.example.demo.utils.LoggerUtil;
import org.springframework.stereotype.Component;

@Component
public class CommonValidator {

    protected void validateCondition(boolean condition, String errorMessage) {
        if (!condition) {
            LoggerUtil.error(errorMessage);
            throw new AssertionError(errorMessage);
        }
    }
}
