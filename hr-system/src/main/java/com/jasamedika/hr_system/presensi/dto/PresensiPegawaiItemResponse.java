package com.jasamedika.hr_system.presensi.dto;

public record PresensiPegawaiItemResponse(long tglAbsensi, String jamMasuk, String jamKeluar, String namaStatus, String keterangan) {
}
