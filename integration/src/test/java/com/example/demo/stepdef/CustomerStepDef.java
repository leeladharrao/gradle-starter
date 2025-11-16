package com.example.demo.stepdef;

import com.example.demo.context.ScenarioContext;
import com.example.demo.utils.LoggerUtil;
import io.cucumber.java.en.Given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CustomerStepDef {

    @Autowired
    private ScenarioContext scenarioContext;

    @Given("I have a customer with customerId {int} and customerName {string}")
    public void setupCustomer(Integer customerId, String customerName) {
        LoggerUtil.testStep("Setting up customer with customerId: " + customerId + ", name: " + customerName);
        LoggerUtil.info("Customer setup completed");
    }
}
