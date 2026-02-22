package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jenis_kelamin")
public class JenisKelamin {

    @Id
    @Column(name = "kd_jenis_kelamin")
    private Integer kdJenisKelamin;

    @Column(nullable = false, length = 40)
    private String namaJenisKelamin;

    public Integer getKdJenisKelamin() {
        return kdJenisKelamin;
    }

    public void setKdJenisKelamin(Integer kdJenisKelamin) {
        this.kdJenisKelamin = kdJenisKelamin;
    }

    public String getNamaJenisKelamin() {
        return namaJenisKelamin;
    }

    public void setNamaJenisKelamin(String namaJenisKelamin) {
        this.namaJenisKelamin = namaJenisKelamin;
    }
}
