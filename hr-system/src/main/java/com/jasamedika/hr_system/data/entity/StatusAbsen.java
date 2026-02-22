package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "status_absen")
public class StatusAbsen {

    @Id
    @Column(name = "kd_status")
    private Integer kdStatus;

    @Column(nullable = false, length = 50)
    private String namaStatus;

    @Column(nullable = false)
    private boolean bisaUntukIzin;

    public Integer getKdStatus() {
        return kdStatus;
    }

    public void setKdStatus(Integer kdStatus) {
        this.kdStatus = kdStatus;
    }

    public String getNamaStatus() {
        return namaStatus;
    }

    public void setNamaStatus(String namaStatus) {
        this.namaStatus = namaStatus;
    }

    public boolean isBisaUntukIzin() {
        return bisaUntukIzin;
    }

    public void setBisaUntukIzin(boolean bisaUntukIzin) {
        this.bisaUntukIzin = bisaUntukIzin;
    }
}
