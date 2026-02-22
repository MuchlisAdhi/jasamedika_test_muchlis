package com.jasamedika.hr_system.pegawai.dto;

public class PegawaiFormRequest {

    private String idUser;
    private String namaLengkap;
    private String email;
    private String tempatLahir;
    private Long tanggalLahir;
    private Integer kdJenisKelamin;
    private Integer kdPendidikan;
    private Integer kdJabatan;
    private Integer kdDepartemen;
    private Integer kdUnitKerja;
    private String password;
    private String passwordC;
    private String nikUser;

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public Long getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(Long tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public Integer getKdJenisKelamin() {
        return kdJenisKelamin;
    }

    public void setKdJenisKelamin(Integer kdJenisKelamin) {
        this.kdJenisKelamin = kdJenisKelamin;
    }

    public Integer getKdPendidikan() {
        return kdPendidikan;
    }

    public void setKdPendidikan(Integer kdPendidikan) {
        this.kdPendidikan = kdPendidikan;
    }

    public Integer getKdJabatan() {
        return kdJabatan;
    }

    public void setKdJabatan(Integer kdJabatan) {
        this.kdJabatan = kdJabatan;
    }

    public Integer getKdDepartemen() {
        return kdDepartemen;
    }

    public void setKdDepartemen(Integer kdDepartemen) {
        this.kdDepartemen = kdDepartemen;
    }

    public Integer getKdUnitKerja() {
        return kdUnitKerja;
    }

    public void setKdUnitKerja(Integer kdUnitKerja) {
        this.kdUnitKerja = kdUnitKerja;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordC() {
        return passwordC;
    }

    public void setPasswordC(String passwordC) {
        this.passwordC = passwordC;
    }

    public String getNikUser() {
        return nikUser;
    }

    public void setNikUser(String nikUser) {
        this.nikUser = nikUser;
    }
}
