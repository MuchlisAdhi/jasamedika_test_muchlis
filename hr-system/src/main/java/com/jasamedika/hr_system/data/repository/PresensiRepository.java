package com.jasamedika.hr_system.data.repository;

import com.jasamedika.hr_system.data.entity.Presensi;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresensiRepository extends JpaRepository<Presensi, Long> {

    Optional<Presensi> findByUserIdUserAndTglAbsensi(String idUser, LocalDate tglAbsensi);

    List<Presensi> findByTglAbsensiBetweenOrderByTglAbsensiAsc(LocalDate tglAwal, LocalDate tglAkhir);

    List<Presensi> findByUserIdUserAndTglAbsensiBetweenOrderByTglAbsensiAsc(
        String idUser,
        LocalDate tglAwal,
        LocalDate tglAkhir
    );
}
