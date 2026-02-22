package com.jasamedika.hr_system.auth.dto;

public record UserInfoResponse(
    String profile,
    String idUser,
    String namaLengkap,
    String tempatLahir,
    long tanggalLahir,
    String email,
    String password,
    String nikUser,
    Integer kdJabatan,
    String namaJabatan,
    Integer kdDepartemen,
    String namaDepartemen,
    Integer kdUnitKerja,
    String namaUnitKerja,
    Integer kdJenisKelamin,
    String namaJenisKelamin,
    Integer kdPendidikan,
    String namaPendidikan,
    String photo
) {
}
