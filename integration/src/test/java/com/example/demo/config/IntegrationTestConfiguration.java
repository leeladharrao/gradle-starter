package com.example.demo.config;

import com.example.demo.DemoApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;

@Configuration
@SpringBootTest(classes = DemoApplication.class)  // Point to main app
public class IntegrationTestConfiguration {
}