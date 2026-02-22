package com.jasamedika.hr_system.pegawai;

import com.jasamedika.hr_system.auth.dto.UserInfoResponse;
import com.jasamedika.hr_system.common.exception.BusinessException;
import com.jasamedika.hr_system.common.util.EpochDateConverter;
import com.jasamedika.hr_system.common.util.UserInfoMapper;
import com.jasamedika.hr_system.data.entity.Jabatan;
import com.jasamedika.hr_system.data.entity.JenisKelamin;
import com.jasamedika.hr_system.data.entity.Pendidikan;
import com.jasamedika.hr_system.data.entity.UnitKerja;
import com.jasamedika.hr_system.data.entity.UserAccount;
import com.jasamedika.hr_system.data.entity.UserProfile;
import com.jasamedika.hr_system.data.repository.DepartemenRepository;
import com.jasamedika.hr_system.data.repository.JabatanRepository;
import com.jasamedika.hr_system.data.repository.JenisKelaminRepository;
import com.jasamedika.hr_system.data.repository.PendidikanRepository;
import com.jasamedika.hr_system.data.repository.UnitKerjaRepository;
import com.jasamedika.hr_system.data.repository.UserAccountRepository;
import com.jasamedika.hr_system.pegawai.dto.ComboDepartemenHrdResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboDepartemenResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboJabatanResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboJenisKelaminResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboPendidikanResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboUnitKerjaResponse;
import com.jasamedika.hr_system.pegawai.dto.PegawaiFormRequest;
import com.jasamedika.hr_system.security.CurrentUserService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PegawaiService {

    private final JabatanRepository jabatanRepository;
    private final DepartemenRepository departemenRepository;
    private final UnitKerjaRepository unitKerjaRepository;
    private final PendidikanRepository pendidikanRepository;
    private final JenisKelaminRepository jenisKelaminRepository;
    private final UserAccountRepository userAccountRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    private final EpochDateConverter epochDateConverter;
    private final UserInfoMapper userInfoMapper;
    private final Path uploadDir;

    public PegawaiService(
        JabatanRepository jabatanRepository,
        DepartemenRepository departemenRepository,
        UnitKerjaRepository unitKerjaRepository,
        PendidikanRepository pendidikanRepository,
        JenisKelaminRepository jenisKelaminRepository,
        UserAccountRepository userAccountRepository,
        CurrentUserService currentUserService,
        PasswordEncoder passwordEncoder,
        EpochDateConverter epochDateConverter,
        UserInfoMapper userInfoMapper,
        @Value("${app.upload.photo-dir:./uploads/photos}") String uploadDir
    ) {
        this.jabatanRepository = jabatanRepository;
        this.departemenRepository = departemenRepository;
        this.unitKerjaRepository = unitKerjaRepository;
        this.pendidikanRepository = pendidikanRepository;
        this.jenisKelaminRepository = jenisKelaminRepository;
        this.userAccountRepository = userAccountRepository;
        this.currentUserService = currentUserService;
        this.passwordEncoder = passwordEncoder;
        this.epochDateConverter = epochDateConverter;
        this.userInfoMapper = userInfoMapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<ComboJabatanResponse> comboJabatan() {
        return jabatanRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparingInt(data -> safeInteger(data.getKdJabatan())))
            .map(data -> new ComboJabatanResponse(data.getKdJabatan(), data.getNamaJabatan()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ComboDepartemenResponse> comboDepartemen() {
        return departemenRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparingInt(data -> safeInteger(data.getKdDepartemen())))
            .map(data -> new ComboDepartemenResponse(data.getKdDepartemen(), data.getNamaDepartemen()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ComboUnitKerjaResponse> comboUnitKerja() {
        return unitKerjaRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparingInt(data -> safeInteger(data.getKdUnitKerja())))
            .map(data -> new ComboUnitKerjaResponse(data.getKdUnitKerja(), data.getNamaUnitKerja()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ComboPendidikanResponse> comboPendidikan() {
        return pendidikanRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparingInt(data -> safeInteger(data.getKdPendidikan())))
            .map(data -> new ComboPendidikanResponse(data.getKdPendidikan(), data.getNamaPendidikan()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ComboJenisKelaminResponse> comboJenisKelamin() {
        return jenisKelaminRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparingInt(data -> safeInteger(data.getKdJenisKelamin())))
            .map(data -> new ComboJenisKelaminResponse(data.getKdJenisKelamin(), data.getNamaJenisKelamin()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ComboDepartemenHrdResponse> comboDepartemenHrd() {
        return userAccountRepository
            .findAll()
            .stream()
            .filter(user -> user.getDepartemen() != null && user.getDepartemen().isHrd())
            .sorted(Comparator.comparing(user -> safeString(user.getNamaLengkap())))
            .map(user ->
                new ComboDepartemenHrdResponse(
                    user.getNamaLengkap(),
                    user.getJabatan() == null ? null : user.getJabatan().getKdJabatan(),
                    user.getJabatan() == null ? null : user.getJabatan().getNamaJabatan()
                )
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public List<UserInfoResponse> daftarPegawai() {
        UserAccount actor = currentUserService.getCurrentUser();
        ensureAdminOrHrd(actor);

        return userAccountRepository
            .findAll()
            .stream()
            .sorted(Comparator.comparing(user -> safeString(user.getNamaLengkap())))
            .map(userInfoMapper::toResponse)
            .toList();
    }

    @Transactional
    public UserInfoResponse adminTambahPegawai(PegawaiFormRequest request) {
        UserAccount actor = currentUserService.getCurrentUser();
        ensureAdminOrHrd(actor);
        validateMainFields(request);

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Password wajib diisi.");
        }
        if (!request.getPassword().equals(request.getPasswordC())) {
            throw new BusinessException("Konfirmasi password tidak sama.");
        }
        String email = requireNotBlank(request.getEmail(), "email wajib diisi.");
        if (userAccountRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new BusinessException("Email sudah digunakan pegawai lain.");
        }

        UserAccount user = new UserAccount();
        user.setIdUser(UUID.randomUUID().toString());
        user.setProfile(UserProfile.USER);
        user.setCompany(actor.getCompany());
        applyFormToUser(request, user, true);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        userAccountRepository.save(user);
        return userInfoMapper.toResponse(user);
    }

    @Transactional
    public UserInfoResponse adminUbahPegawai(PegawaiFormRequest request) {
        UserAccount actor = currentUserService.getCurrentUser();
        ensureAdminOrHrd(actor);

        if (request.getIdUser() == null || request.getIdUser().isBlank()) {
            throw new BusinessException("idUser wajib diisi untuk update pegawai.");
        }
        String idUser = requireNotBlank(request.getIdUser(), "idUser wajib diisi untuk update pegawai.");

        UserAccount user = userAccountRepository
            .findById(idUser)
            .orElseThrow(() -> new BusinessException("Data pegawai tidak ditemukan."));

        validateMainFields(request);
        String email = requireNotBlank(request.getEmail(), "email wajib diisi.");
        userAccountRepository
            .findByEmailIgnoreCase(email.trim())
            .ifPresent(existing -> {
                if (!existing.getIdUser().equals(user.getIdUser())) {
                    throw new BusinessException("Email sudah digunakan pegawai lain.");
                }
            });

        applyFormToUser(request, user, false);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (!request.getPassword().equals(request.getPasswordC())) {
                throw new BusinessException("Konfirmasi password tidak sama.");
            }
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        userAccountRepository.save(user);
        return userInfoMapper.toResponse(user);
    }

    @Transactional
    public UserInfoResponse adminUbahPhoto(String idUser, String namaFile, MultipartFile file) {
        UserAccount actor = currentUserService.getCurrentUser();
        ensureAdminOrHrd(actor);

        UserAccount user = userAccountRepository
            .findById(idUser)
            .orElseThrow(() -> new BusinessException("Data pegawai tidak ditemukan."));

        String photoPath = savePhotoFile(user.getIdUser(), namaFile, file);
        user.setPhoto(photoPath);
        userAccountRepository.save(user);
        return userInfoMapper.toResponse(user);
    }

    @Transactional
    public UserInfoResponse ubahPhotoSendiri(String namaFile, MultipartFile file) {
        UserAccount user = currentUserService.getCurrentUser();

        String photoPath = savePhotoFile(user.getIdUser(), namaFile, file);
        user.setPhoto(photoPath);
        userAccountRepository.save(user);
        return userInfoMapper.toResponse(user);
    }

    private void validateMainFields(PegawaiFormRequest request) {
        if (request.getNamaLengkap() == null || request.getNamaLengkap().isBlank()) {
            throw new BusinessException("namaLengkap wajib diisi.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessException("email wajib diisi.");
        }
        if (request.getTanggalLahir() == null) {
            throw new BusinessException("tanggalLahir wajib diisi dalam epoch second.");
        }
        if (request.getKdJabatan() == null || request.getKdDepartemen() == null || request.getKdUnitKerja() == null) {
            throw new BusinessException("Data jabatan, departemen, dan unit kerja wajib diisi.");
        }
        if (request.getKdJenisKelamin() == null || request.getKdPendidikan() == null) {
            throw new BusinessException("Data jenis kelamin dan pendidikan wajib diisi.");
        }
    }

    private void applyFormToUser(PegawaiFormRequest request, UserAccount user, boolean newUser) {
        String namaLengkap = requireNotBlank(request.getNamaLengkap(), "namaLengkap wajib diisi.");
        String email = requireNotBlank(request.getEmail(), "email wajib diisi.");

        user.setNamaLengkap(namaLengkap.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setTempatLahir(request.getTempatLahir());
        user.setTanggalLahir(epochDateConverter.toLocalDate(requireNotNull(request.getTanggalLahir(), "tanggalLahir wajib diisi.")));

        Integer kdJabatan = requireNotNull(request.getKdJabatan(), "Data jabatan wajib diisi.");
        Integer kdDepartemen = requireNotNull(request.getKdDepartemen(), "Data departemen wajib diisi.");
        Integer kdUnitKerja = requireNotNull(request.getKdUnitKerja(), "Data unit kerja wajib diisi.");
        Integer kdJenisKelamin = requireNotNull(request.getKdJenisKelamin(), "Data jenis kelamin wajib diisi.");
        Integer kdPendidikan = requireNotNull(request.getKdPendidikan(), "Data pendidikan wajib diisi.");

        user.setJabatan(
            jabatanRepository.findById(kdJabatan).orElseThrow(() -> new BusinessException("Jabatan tidak ditemukan."))
        );
        user.setDepartemen(
            departemenRepository
                .findById(kdDepartemen)
                .orElseThrow(() -> new BusinessException("Departemen tidak ditemukan."))
        );
        user.setUnitKerja(
            unitKerjaRepository.findById(kdUnitKerja).orElseThrow(() -> new BusinessException("Unit kerja tidak ditemukan."))
        );
        user.setJenisKelamin(
            jenisKelaminRepository
                .findById(kdJenisKelamin)
                .orElseThrow(() -> new BusinessException("Jenis kelamin tidak ditemukan."))
        );
        user.setPendidikan(
            pendidikanRepository
                .findById(kdPendidikan)
                .orElseThrow(() -> new BusinessException("Pendidikan tidak ditemukan."))
        );

        if (request.getNikUser() != null && !request.getNikUser().isBlank()) {
            user.setNikUser(request.getNikUser().trim());
        } else if (newUser && (user.getNikUser() == null || user.getNikUser().isBlank())) {
            user.setNikUser("NIK-" + System.currentTimeMillis());
        }

        if (newUser && (user.getPhoto() == null || user.getPhoto().isBlank())) {
            user.setPhoto("/uploads/photos/default-user.png");
        }
    }

    private String savePhotoFile(String idUser, String namaFile, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File photo wajib diisi.");
        }

        String originalName = file.getOriginalFilename() == null ? "photo.jpg" : file.getOriginalFilename();
        String extension = extractExtension(originalName);
        String safeBaseName = (namaFile == null || namaFile.isBlank() ? "photo" : namaFile)
            .replaceAll("[^a-zA-Z0-9-_]", "-")
            .toLowerCase();

        String targetFileName = idUser + "_" + safeBaseName + "_" + System.currentTimeMillis() + extension;

        try {
            Files.createDirectories(uploadDir);
            Path targetFile = uploadDir.resolve(targetFileName);
            file.transferTo(targetFile);
            return "/uploads/photos/" + targetFileName;
        } catch (IOException ex) {
            throw new RuntimeException("Gagal menyimpan file photo", ex);
        }
    }

    private String extractExtension(String originalName) {
        int lastDot = originalName.lastIndexOf('.');
        if (lastDot < 0) {
            return ".jpg";
        }
        String ext = originalName.substring(lastDot).toLowerCase();
        if (ext.length() > 6) {
            return ".jpg";
        }
        return ext;
    }

    private void ensureAdminOrHrd(UserAccount actor) {
        boolean isAdmin = actor.getProfile() == UserProfile.ADMIN;
        boolean isHrd = actor.getDepartemen() != null && actor.getDepartemen().isHrd();
        if (!isAdmin && !isHrd) {
            throw new BusinessException("Hanya admin atau pegawai departemen HRD yang dapat mengakses fitur ini.");
        }
    }

    private String requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(message);
        }
        return value;
    }

    private <T> T requireNotNull(T value, String message) {
        if (value == null) {
            throw new BusinessException(message);
        }
        return value;
    }

    private int safeInteger(Integer value) {
        return Objects.requireNonNullElse(value, 0);
    }

    private String safeString(String value) {
        return Objects.requireNonNullElse(value, "");
    }
}
