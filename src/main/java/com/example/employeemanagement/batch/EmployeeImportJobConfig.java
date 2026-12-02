package com.example.employeemanagement.batch;

import com.example.employeemanagement.entities.EmployeeEntity;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.ChunkOrientedStepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class EmployeeImportJobConfig {

    @Bean
    Step importEmployeeStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            FlatFileItemReader<EmployeeImportRow> employeeImportReader,
                            EmployeeImportProcessor employeeImportProcessor,
                            EmployeeImportWriter employeeImportWriter,
                            EmployeeImportSkipListener importSkipListener) {
        return new ChunkOrientedStepBuilder<EmployeeImportRow, EmployeeEntity>("importEmployeesStep", jobRepository, 2)
                .transactionManager(transactionManager)
                .faultTolerant()
                .skip(IllegalArgumentException.class)
                .skipLimit(1)
                .skipListener(importSkipListener)
                .reader(employeeImportReader)
                .processor(employeeImportProcessor)
                .writer(employeeImportWriter)
                .build();
    }

    @Bean
    Job importEmployeesJob(JobRepository jobRepository, Step importEmployeeStep) {
        return new JobBuilder("importEmployeesJob", jobRepository)
                .start(importEmployeeStep)
                .build();
    }

}
