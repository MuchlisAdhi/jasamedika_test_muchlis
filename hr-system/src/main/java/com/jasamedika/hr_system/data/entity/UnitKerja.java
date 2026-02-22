package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unit_kerja")
public class UnitKerja {

    @Id
    @Column(name = "kd_unit_kerja")
    private Integer kdUnitKerja;

    @Column(nullable = false, length = 80)
    private String namaUnitKerja;

    public Integer getKdUnitKerja() {
        return kdUnitKerja;
    }

    public void setKdUnitKerja(Integer kdUnitKerja) {
        this.kdUnitKerja = kdUnitKerja;
    }

    public String getNamaUnitKerja() {
        return namaUnitKerja;
    }

    public void setNamaUnitKerja(String namaUnitKerja) {
        this.namaUnitKerja = namaUnitKerja;
    }
}
