package com.example.demo.hooks;

import com.example.demo.context.ScenarioContext;
import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BaseHooks {

    @Autowired
    private ScenarioContext scenarioContext;

    @Before
    public void beforeScenario() {
        LoggerUtil.testStep("========== SCENARIO START ==========");
        scenarioContext.clear();
        LoggerUtil.info("Scenario context cleared");
    }

    @After
    public void afterScenario() {
        LoggerUtil.testStep("========== SCENARIO END ==========");
        scenarioContext.clear();
        LoggerUtil.info("Scenario context cleaned up");
    }
}
