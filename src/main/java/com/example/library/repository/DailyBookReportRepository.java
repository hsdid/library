package com.example.library.repository;

import com.example.library.model.DailyBookReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DailyBookReportRepository extends JpaRepository<DailyBookReport, UUID> {
}
