package com.jasamedika.hr_system.auth.dto;

public record LoginResponse(Hasil hasil) {

    public record Hasil(String token, UserInfoResponse info) {
    }
}
