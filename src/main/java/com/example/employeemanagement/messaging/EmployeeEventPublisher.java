package com.example.employeemanagement.messaging;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventPublisher {

    private final JmsTemplate jmsTemplate;

    public EmployeeEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publishCreated(EmployeeCreatedMessage message) {
        jmsTemplate.convertAndSend("employee.demo", message);
    }

}
