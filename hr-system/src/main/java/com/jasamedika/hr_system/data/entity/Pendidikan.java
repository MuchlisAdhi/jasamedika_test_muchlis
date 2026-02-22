package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pendidikan")
public class Pendidikan {

    @Id
    @Column(name = "kd_pendidikan")
    private Integer kdPendidikan;

    @Column(nullable = false, length = 80)
    private String namaPendidikan;

    public Integer getKdPendidikan() {
        return kdPendidikan;
    }

    public void setKdPendidikan(Integer kdPendidikan) {
        this.kdPendidikan = kdPendidikan;
    }

    public String getNamaPendidikan() {
        return namaPendidikan;
    }

    public void setNamaPendidikan(String namaPendidikan) {
        this.namaPendidikan = namaPendidikan;
    }
}
