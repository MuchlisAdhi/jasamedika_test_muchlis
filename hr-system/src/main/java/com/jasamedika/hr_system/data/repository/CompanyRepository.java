package com.jasamedika.hr_system.data.repository;

import com.jasamedika.hr_system.data.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}
