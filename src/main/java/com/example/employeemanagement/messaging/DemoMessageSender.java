//package com.example.employeemanagement.messaging;
//
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.jms.core.JmsTemplate;
//
//@Configuration
//public class DemoMessageSender {
//
//    @Bean
//    ApplicationRunner sendDemoMessage(JmsTemplate jmsTemplate) {
//        return args -> jmsTemplate.convertAndSend(
//                "employee.demo",
//                new EmployeeCreatedMessage(101L, "maya@example.com", 7L));
//    }
//}
