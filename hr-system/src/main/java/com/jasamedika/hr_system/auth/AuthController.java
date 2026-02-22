package com.jasamedika.hr_system.auth;

import com.jasamedika.hr_system.auth.dto.InitDataRequest;
import com.jasamedika.hr_system.auth.dto.InitDataResponse;
import com.jasamedika.hr_system.auth.dto.LoginRequest;
import com.jasamedika.hr_system.auth.dto.LoginResponse;
import com.jasamedika.hr_system.auth.dto.MessageResponse;
import com.jasamedika.hr_system.auth.dto.UbahPasswordSendiriRequest;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/init-data")
    public InitDataResponse initData(@ModelAttribute InitDataRequest request) {
        return authService.initData(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@ModelAttribute LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/ubah-password-sendiri")
    public MessageResponse ubahPasswordSendiri(@ModelAttribute UbahPasswordSendiriRequest request) {
        return authService.ubahPasswordSendiri(request);
    }
}
