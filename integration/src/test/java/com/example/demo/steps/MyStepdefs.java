package com.example.demo.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class MyStepdefs {
    @Given("the application is started")
    public void theApplicationIsStarted() {
        System.out.println("this is test");
    }

    @When("I check the application status")
    public void iCheckTheApplicationStatus() {
        System.out.println("this is test 2");
    }

    @Then("the application should be running")
    public void theApplicationShouldBeRunning() {
        System.out.println("this is test 3");
    }
}
