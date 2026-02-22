package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
    name = "presensi",
    uniqueConstraints = @UniqueConstraint(name = "uk_presensi_user_tgl", columnNames = {"id_user", "tgl_absensi"})
)
public class Presensi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user", nullable = false)
    private UserAccount user;

    @Column(name = "tgl_absensi", nullable = false)
    private LocalDate tglAbsensi;

    private LocalTime jamMasuk;

    private LocalTime jamKeluar;

    @Column(length = 255)
    private String keterangan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kd_status", nullable = false)
    private StatusAbsen statusAbsen;

    public Long getId() {
        return id;
    }

    public UserAccount getUser() {
        return user;
    }

    public void setUser(UserAccount user) {
        this.user = user;
    }

    public LocalDate getTglAbsensi() {
        return tglAbsensi;
    }

    public void setTglAbsensi(LocalDate tglAbsensi) {
        this.tglAbsensi = tglAbsensi;
    }

    public LocalTime getJamMasuk() {
        return jamMasuk;
    }

    public void setJamMasuk(LocalTime jamMasuk) {
        this.jamMasuk = jamMasuk;
    }

    public LocalTime getJamKeluar() {
        return jamKeluar;
    }

    public void setJamKeluar(LocalTime jamKeluar) {
        this.jamKeluar = jamKeluar;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public StatusAbsen getStatusAbsen() {
        return statusAbsen;
    }

    public void setStatusAbsen(StatusAbsen statusAbsen) {
        this.statusAbsen = statusAbsen;
    }
}
