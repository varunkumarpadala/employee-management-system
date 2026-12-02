package com.example.employeemanagement.controllers;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BatchJobController {

    private final Job employeeImportJob;

    private final JobOperator jobOperator;

    public BatchJobController(@Qualifier("importEmployeesJob") Job employeeImportJob, JobOperator jobOperator) {
        this.employeeImportJob = employeeImportJob;
        this.jobOperator = jobOperator;
    }

    @PostMapping("/api/admin/batch/employee-import")
    public ResponseEntity<String> startEmployeeImportJob() throws Exception {
        var parameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobOperator.start(employeeImportJob, parameters);
        return ResponseEntity.ok().body("Import execution " + jobExecution.getId() +
                " status " +  jobExecution.getStatus());
    }

}
