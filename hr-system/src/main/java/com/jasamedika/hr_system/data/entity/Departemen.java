package com.jasamedika.hr_system.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departemen")
public class Departemen {

    @Id
    @Column(name = "kd_departemen")
    private Integer kdDepartemen;

    @Column(nullable = false, length = 80)
    private String namaDepartemen;

    @Column(nullable = false)
    private boolean hrd;

    public Integer getKdDepartemen() {
        return kdDepartemen;
    }

    public void setKdDepartemen(Integer kdDepartemen) {
        this.kdDepartemen = kdDepartemen;
    }

    public String getNamaDepartemen() {
        return namaDepartemen;
    }

    public void setNamaDepartemen(String namaDepartemen) {
        this.namaDepartemen = namaDepartemen;
    }

    public boolean isHrd() {
        return hrd;
    }

    public void setHrd(boolean hrd) {
        this.hrd = hrd;
    }
}
