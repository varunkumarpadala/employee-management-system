package com.example.employeemanagement.jobs;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

public class QuartzDemo implements Job {

    private static final Logger log = LoggerFactory.getLogger(QuartzDemo.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Quartz job fired at: {}", Instant.now());
    }
}
