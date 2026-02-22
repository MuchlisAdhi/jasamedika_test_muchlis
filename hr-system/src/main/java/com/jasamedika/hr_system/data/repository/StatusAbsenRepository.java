package com.jasamedika.hr_system.data.repository;

import com.jasamedika.hr_system.data.entity.StatusAbsen;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusAbsenRepository extends JpaRepository<StatusAbsen, Integer> {

    List<StatusAbsen> findByBisaUntukIzinTrueOrderByKdStatusAsc();
}
