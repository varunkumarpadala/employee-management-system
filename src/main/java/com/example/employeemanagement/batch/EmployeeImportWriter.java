package com.example.employeemanagement.batch;

import com.example.employeemanagement.entities.EmployeeEntity;
import com.example.employeemanagement.repositories.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class EmployeeImportWriter implements ItemWriter<EmployeeEntity> {

    private static final Logger log = LoggerFactory.getLogger(EmployeeImportWriter.class);
    private final EmployeeRepository employeeRepository;

    public EmployeeImportWriter(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }


    @Override
    public void write(Chunk<? extends EmployeeEntity> chunk) throws Exception {
        employeeRepository.saveAll(chunk);
        log.info("Saved {} imported employees", chunk.size());
    }
}
