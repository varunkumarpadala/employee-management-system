package com.example.employeemanagement.scheduler;

import com.example.employeemanagement.repositories.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class SchedulerDemo {

    private static final Logger log = LoggerFactory.getLogger(SchedulerDemo.class);

    private final EmployeeRepository employeeRepository;

    public SchedulerDemo(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }


    @Scheduled(fixedDelay = 10_000)
    public void currentEmployeeCount() {
        long count = employeeRepository.count();
        log.info("Number of employees found: {}", count);
    }

    @Scheduled(cron = "0 48 19 * * SAT", zone = "Asia/Kolkata")
    public void run() {
        log.info("Cron job ran at: {}", LocalTime.now());
    }
}
