package com.example.employeemanagement.config;

import com.example.employeemanagement.jobs.QuartzDemo;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    @Bean
    JobDetail quartzDemoJobDetail() {
        return JobBuilder.newJob(QuartzDemo.class)
                .withIdentity("quartzDemoJob")
                .storeDurably()
                .build();
    }

    @Bean
    Trigger quartzDemoJobTrigger(JobDetail quartzDemoJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(quartzDemoJobDetail)
                .withIdentity("quartzDemoTrigger")
                .startNow()
                .withSchedule(
                        SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInSeconds(15)
                                .repeatForever()
                )
                .build();
    }
}
