package com.example.employeemanagement.batch;

import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class EmployeeImportReaderConfig {

    @Bean
    FlatFileItemReader<EmployeeImportRow> employeeImportReader() {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("firstName" ,"lastName", "email", "departmentId");

        return new FlatFileItemReaderBuilder<EmployeeImportRow>()
                .name("employeeImportReader")
                .resource(new ClassPathResource("employee-import.csv"))
                .linesToSkip(1)
                .lineTokenizer(tokenizer)
                .fieldSetMapper(fields -> new EmployeeImportRow(
                        fields.readString("firstName"),
                        fields.readString("lastName"),
                        fields.readString("email"),
                        fields.readLong("departmentId")
                ))
                .build();
    }

}
