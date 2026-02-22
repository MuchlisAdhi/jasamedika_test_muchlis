package com.jasamedika.hr_system.auth;

import com.jasamedika.hr_system.auth.dto.InitDataRequest;
import com.jasamedika.hr_system.auth.dto.InitDataResponse;
import com.jasamedika.hr_system.auth.dto.LoginRequest;
import com.jasamedika.hr_system.auth.dto.LoginResponse;
import com.jasamedika.hr_system.auth.dto.MessageResponse;
import com.jasamedika.hr_system.auth.dto.UbahPasswordSendiriRequest;
import com.jasamedika.hr_system.common.exception.BusinessException;
import com.jasamedika.hr_system.common.util.EpochDateConverter;
import com.jasamedika.hr_system.common.util.UserInfoMapper;
import com.jasamedika.hr_system.data.entity.Company;
import com.jasamedika.hr_system.data.entity.UserAccount;
import com.jasamedika.hr_system.data.entity.UserProfile;
import com.jasamedika.hr_system.data.repository.CompanyRepository;
import com.jasamedika.hr_system.data.repository.DepartemenRepository;
import com.jasamedika.hr_system.data.repository.JabatanRepository;
import com.jasamedika.hr_system.data.repository.JenisKelaminRepository;
import com.jasamedika.hr_system.data.repository.PendidikanRepository;
import com.jasamedika.hr_system.data.repository.UnitKerjaRepository;
import com.jasamedika.hr_system.data.repository.UserAccountRepository;
import com.jasamedika.hr_system.security.CurrentUserService;
import com.jasamedika.hr_system.security.TokenService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CompanyRepository companyRepository;
    private final UserAccountRepository userAccountRepository;
    private final JabatanRepository jabatanRepository;
    private final DepartemenRepository departemenRepository;
    private final UnitKerjaRepository unitKerjaRepository;
    private final JenisKelaminRepository jenisKelaminRepository;
    private final PendidikanRepository pendidikanRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final CurrentUserService currentUserService;
    private final UserInfoMapper userInfoMapper;
    private final EpochDateConverter epochDateConverter;

    public AuthService(
        CompanyRepository companyRepository,
        UserAccountRepository userAccountRepository,
        JabatanRepository jabatanRepository,
        DepartemenRepository departemenRepository,
        UnitKerjaRepository unitKerjaRepository,
        JenisKelaminRepository jenisKelaminRepository,
        PendidikanRepository pendidikanRepository,
        PasswordEncoder passwordEncoder,
        TokenService tokenService,
        CurrentUserService currentUserService,
        UserInfoMapper userInfoMapper,
        EpochDateConverter epochDateConverter
    ) {
        this.companyRepository = companyRepository;
        this.userAccountRepository = userAccountRepository;
        this.jabatanRepository = jabatanRepository;
        this.departemenRepository = departemenRepository;
        this.unitKerjaRepository = unitKerjaRepository;
        this.jenisKelaminRepository = jenisKelaminRepository;
        this.pendidikanRepository = pendidikanRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.currentUserService = currentUserService;
        this.userInfoMapper = userInfoMapper;
        this.epochDateConverter = epochDateConverter;
    }

    @Transactional
    public InitDataResponse initData(InitDataRequest request) {
        validateInitRequest(request);

        if (companyRepository.count() > 0 || userAccountRepository.count() > 0) {
            throw new BusinessException("Data awal perusahaan sudah dibuat sebelumnya.");
        }

        Company company = new Company();
        company.setNamaPerusahaan(request.getPerusahaan().trim());
        companyRepository.save(company);

        String generatedEmail = generateAdminEmail(request.getPerusahaan());
        String generatedPassword = "Adm!" + UUID.randomUUID().toString().substring(0, 8);

        UserAccount admin = new UserAccount();
        admin.setIdUser(UUID.randomUUID().toString());
        admin.setCompany(company);
        admin.setProfile(UserProfile.ADMIN);
        admin.setNamaLengkap(request.getNamaAdmin().trim());
        admin.setTempatLahir("Bandung");
        admin.setTanggalLahir(LocalDate.of(1990, 1, 1));
        admin.setEmail(generatedEmail);
        admin.setPasswordHash(passwordEncoder.encode(generatedPassword));
        admin.setNikUser("NIK-" + System.currentTimeMillis());
        admin.setJabatan(jabatanRepository.findById(1).orElseThrow(() -> new BusinessException("Data jabatan default tidak ditemukan.")));
        admin.setDepartemen(
            departemenRepository.findById(1).orElseThrow(() -> new BusinessException("Data departemen default tidak ditemukan."))
        );
        admin.setUnitKerja(
            unitKerjaRepository.findById(1).orElseThrow(() -> new BusinessException("Data unit kerja default tidak ditemukan."))
        );
        admin.setJenisKelamin(
            jenisKelaminRepository.findById(1).orElseThrow(() -> new BusinessException("Data jenis kelamin default tidak ditemukan."))
        );
        admin.setPendidikan(
            pendidikanRepository.findById(3).orElseThrow(() -> new BusinessException("Data pendidikan default tidak ditemukan."))
        );
        admin.setPhoto("/uploads/photos/default-admin.png");
        userAccountRepository.save(admin);

        return new InitDataResponse(generatedEmail, generatedPassword, admin.getProfile().name());
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessException("Email wajib diisi.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Password wajib diisi.");
        }

        UserAccount user = userAccountRepository
            .findByEmailIgnoreCase(request.getEmail().trim())
            .orElseThrow(() -> new BusinessException("Email atau password tidak valid."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("Email atau password tidak valid.");
        }

        String token = tokenService.generateToken(user.getIdUser());
        return new LoginResponse(new LoginResponse.Hasil(token, userInfoMapper.toResponse(user)));
    }

    @Transactional
    public MessageResponse ubahPasswordSendiri(UbahPasswordSendiriRequest request) {
        if (request.getPasswordAsli() == null || request.getPasswordAsli().isBlank()) {
            throw new BusinessException("Password asli wajib diisi.");
        }
        if (request.getPasswordBaru1() == null || request.getPasswordBaru1().isBlank()) {
            throw new BusinessException("Password baru wajib diisi.");
        }
        if (!request.getPasswordBaru1().equals(request.getPasswordBaru2())) {
            throw new BusinessException("Konfirmasi password baru tidak sama.");
        }

        UserAccount user = currentUserService.getCurrentUser();
        if (!passwordEncoder.matches(request.getPasswordAsli(), user.getPasswordHash())) {
            throw new BusinessException("Password asli tidak cocok.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getPasswordBaru1()));
        userAccountRepository.save(user);
        return new MessageResponse("Password berhasil diubah.");
    }

    private void validateInitRequest(InitDataRequest request) {
        if (request.getNamaAdmin() == null || request.getNamaAdmin().isBlank()) {
            throw new BusinessException("namaAdmin wajib diisi.");
        }
        if (request.getPerusahaan() == null || request.getPerusahaan().isBlank()) {
            throw new BusinessException("perusahaan wajib diisi.");
        }
    }

    private String generateAdminEmail(String companyName) {
        String companySlug = companyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (companySlug.isBlank()) {
            companySlug = "company";
        }
        String email = "admin@" + companySlug + ".local";
        if (!userAccountRepository.existsByEmailIgnoreCase(email)) {
            return email;
        }
        return "admin" + epochDateConverter.toEpochSecond(epochDateConverter.currentDate()) + "@" + companySlug + ".local";
    }
}
