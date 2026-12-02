package com.example.employeemanagement.batch;

import com.example.employeemanagement.entities.EmployeeEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.stereotype.Component;

@Component
public class EmployeeImportSkipListener implements SkipListener<EmployeeImportRow, EmployeeEntity> {

    private static final Logger log = LoggerFactory.getLogger(EmployeeImportSkipListener.class);

    @Override
    public void onSkipInProcess(EmployeeImportRow employeeImportRow, Throwable throwable) {
        log.warn("Skipped Employee email={} departmentId={} reason={}",
                employeeImportRow.email(),
                employeeImportRow.departmentId(),
                throwable.getMessage());
    }
}
