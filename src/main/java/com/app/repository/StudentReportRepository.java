
package com.app.repository;

import java.util.UUID;

import com.app.config.WriteableRepository;
import com.app.entity.StudentReport;

public interface StudentReportRepository
        extends WriteableRepository<StudentReport, UUID> {
}
