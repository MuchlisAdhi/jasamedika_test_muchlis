package com.jasamedika.hr_system.presensi.dto;

public record PresensiAdminItemResponse(
    String idUser,
    String namaLengkap,
    long tglAbsensi,
    String jamMasuk,
    String jamKeluar,
    String namaStatus,
    String keterangan
) {
}
