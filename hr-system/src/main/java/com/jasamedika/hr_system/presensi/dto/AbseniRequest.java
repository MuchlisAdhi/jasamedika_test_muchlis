package com.jasamedika.hr_system.presensi.dto;

public class AbseniRequest {

    private Long tglAbsensi;
    private Integer kdStatus;
    private String keterangan;

    public Long getTglAbsensi() {
        return tglAbsensi;
    }

    public void setTglAbsensi(Long tglAbsensi) {
        this.tglAbsensi = tglAbsensi;
    }

    public Integer getKdStatus() {
        return kdStatus;
    }

    public void setKdStatus(Integer kdStatus) {
        this.kdStatus = kdStatus;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
