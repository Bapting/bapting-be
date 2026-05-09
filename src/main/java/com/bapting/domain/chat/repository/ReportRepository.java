package com.bapting.domain.chat.repository;

import com.bapting.domain.chat.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
}
