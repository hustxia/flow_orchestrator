package com.flow_orchestrator;

import org.activiti.spring.boot.ActivitiMethodSecurityAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {ActivitiMethodSecurityAutoConfiguration.class})
public class FlowOrchestratorApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlowOrchestratorApplication.class, args);
    }
}
