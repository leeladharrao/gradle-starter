package com.example.demo.runner;

import com.example.demo.DemoApplication;
import com.example.demo.config.IntegrationInfrastructureConfiguration;
import com.example.demo.config.MockInfrastructureConfiguration;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(
    classes = {
        DemoApplication.class, 
        MockInfrastructureConfiguration.class,
        IntegrationInfrastructureConfiguration.class
    },
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
public class CucumberConfiguration {
}
