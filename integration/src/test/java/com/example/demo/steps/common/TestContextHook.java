package com.example.demo.steps.common;

import com.example.demo.context.TestContext;
import io.cucumber.java.Before;
import io.cucumber.java.After;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Test Context Hook
 * Manages test context lifecycle (initialization and cleanup)
 * This hook runs before and after each scenario
 */
public class TestContextHook {
    
    @Autowired
    private TestContext testContext;
    
    @Before
    public void setUp() {
        testContext.initialize();
    }
    
    @After
    public void tearDown() {
        // Context will be cleared automatically by Spring when scenario ends
        // due to cucumber-glue scope, but we can add custom cleanup here if needed
        testContext.clear();
    }
}

