package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jabatan")
public class Jabatan {

    @Id
    @Column(name = "kd_jabatan")
    private Integer kdJabatan;

    @Column(nullable = false, length = 80)
    private String namaJabatan;

    public Integer getKdJabatan() {
        return kdJabatan;
    }

    public void setKdJabatan(Integer kdJabatan) {
        this.kdJabatan = kdJabatan;
    }

    public String getNamaJabatan() {
        return namaJabatan;
    }

    public void setNamaJabatan(String namaJabatan) {
        this.namaJabatan = namaJabatan;
    }
}
