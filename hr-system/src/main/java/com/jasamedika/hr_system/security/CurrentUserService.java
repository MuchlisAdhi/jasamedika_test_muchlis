package com.jasamedika.hr_system.security;

import com.jasamedika.hr_system.common.exception.BusinessException;
import com.jasamedika.hr_system.data.entity.UserAccount;
import com.jasamedika.hr_system.data.repository.UserAccountRepository;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    private final UserAccountRepository userAccountRepository;

    public CurrentUserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BusinessException("User tidak terautentikasi.");
        }
        String userId = authentication.getName();
        if (userId == null || userId.isBlank()) {
            throw new BusinessException("User tidak terautentikasi.");
        }
        String safeUserId = Objects.requireNonNull(userId);

        return userAccountRepository
            .findById(safeUserId)
            .orElseThrow(() -> new BusinessException("Data user login tidak ditemukan."));
    }
}
