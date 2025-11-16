package com.example.demo.hooks;

import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.Before;
import org.springframework.stereotype.Component;

@Component
public class DataSetupHook {

    @Before(order = 10)
    public void setupTestData() {
        LoggerUtil.testStep("Setting up test data (future scope)");
        // TODO: Implement data setup when needed
    }
}
