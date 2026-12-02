package com.example.employeemanagement.messaging;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class DemoMessageListener {

    @JmsListener(destination = "employee.demo", containerFactory = "demoJmsListenerContainerFactory")
    public void receiveMessage(EmployeeCreatedMessage message) {
        System.out.println("Received from queue: " + message);
    }

}
