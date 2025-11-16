package com.example.demo.stepdef;

import com.example.demo.context.ScenarioContext;
import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.en.Given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AccountStepDef {

    @Autowired
    private ScenarioContext scenarioContext;

    @Given("I have an account with targetId {int} and customerId {int}")
    public void setupAccount(Integer targetId, Integer customerId) {
        LoggerUtil.testStep("Setting up account with targetId: " + targetId + ", customerId: " + customerId);
        scenarioContext.put("targetId", targetId);
        scenarioContext.put("customerId", customerId);
        LoggerUtil.info("Account setup completed");
    }
}
