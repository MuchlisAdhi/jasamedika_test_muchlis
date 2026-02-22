package com.jasamedika.hr_system.presensi;

import com.jasamedika.hr_system.common.exception.BusinessException;
import com.jasamedika.hr_system.common.util.AppConstants;
import com.jasamedika.hr_system.common.util.EpochDateConverter;
import com.jasamedika.hr_system.data.entity.Presensi;
import com.jasamedika.hr_system.data.entity.StatusAbsen;
import com.jasamedika.hr_system.data.entity.UserAccount;
import com.jasamedika.hr_system.data.entity.UserProfile;
import com.jasamedika.hr_system.data.repository.PresensiRepository;
import com.jasamedika.hr_system.data.repository.StatusAbsenRepository;
import com.jasamedika.hr_system.presensi.dto.AbseniRequest;
import com.jasamedika.hr_system.presensi.dto.JamKeluarResponse;
import com.jasamedika.hr_system.presensi.dto.JamMasukResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiAdminItemResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiMessageResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiPegawaiItemResponse;
import com.jasamedika.hr_system.presensi.dto.StatusAbsenComboResponse;
import com.jasamedika.hr_system.security.CurrentUserService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PresensiService {

    private static final DateTimeFormatter JAM_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final PresensiRepository presensiRepository;
    private final StatusAbsenRepository statusAbsenRepository;
    private final CurrentUserService currentUserService;
    private final EpochDateConverter epochDateConverter;

    public PresensiService(
        PresensiRepository presensiRepository,
        StatusAbsenRepository statusAbsenRepository,
        CurrentUserService currentUserService,
        EpochDateConverter epochDateConverter
    ) {
        this.presensiRepository = presensiRepository;
        this.statusAbsenRepository = statusAbsenRepository;
        this.currentUserService = currentUserService;
        this.epochDateConverter = epochDateConverter;
    }

    @Transactional(readOnly = true)
    public List<StatusAbsenComboResponse> comboStatusAbsen(Long tglAwal, Long tglAkhir) {
        validateRange(tglAwal, tglAkhir);
        return statusAbsenRepository
            .findByBisaUntukIzinTrueOrderByKdStatusAsc()
            .stream()
            .map(status -> new StatusAbsenComboResponse(requireNotNull(status.getKdStatus()), status.getNamaStatus()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PresensiAdminItemResponse> daftarAdmin(Long tglAwal, Long tglAkhir) {
        UserAccount actor = currentUserService.getCurrentUser();
        ensureAdminOrHrd(actor);

        LocalDate[] range = validateRange(tglAwal, tglAkhir);
        return presensiRepository
            .findByTglAbsensiBetweenOrderByTglAbsensiAsc(range[0], range[1])
            .stream()
            .sorted(Comparator.comparing(Presensi::getTglAbsensi).thenComparing(p -> safeString(p.getUser().getNamaLengkap())))
            .map(this::toAdminItem)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PresensiPegawaiItemResponse> daftarPegawai(Long tglAwal, Long tglAkhir) {
        UserAccount user = currentUserService.getCurrentUser();
        LocalDate[] range = validateRange(tglAwal, tglAkhir);

        return presensiRepository
            .findByUserIdUserAndTglAbsensiBetweenOrderByTglAbsensiAsc(user.getIdUser(), range[0], range[1])
            .stream()
            .map(this::toPegawaiItem)
            .toList();
    }

    @Transactional
    public JamMasukResponse checkIn() {
        UserAccount user = currentUserService.getCurrentUser();
        LocalDate today = epochDateConverter.currentDate();
        LocalTime currentTime = epochDateConverter.currentTime().withNano(0);
        StatusAbsen hadirStatus = statusAbsenRepository
            .findById(AppConstants.STATUS_HADIR)
            .orElseThrow(() -> new BusinessException("Status hadir default tidak ditemukan."));

        Presensi presensi = presensiRepository.findByUserIdUserAndTglAbsensi(user.getIdUser(), today).orElse(null);
        if (presensi != null && presensi.getJamMasuk() != null) {
            throw new BusinessException("Anda sudah melakukan check-in hari ini.");
        }

        if (presensi == null) {
            presensi = new Presensi();
            presensi.setUser(user);
            presensi.setTglAbsensi(today);
            presensi.setStatusAbsen(hadirStatus);
        } else if (presensi.getStatusAbsen().isBisaUntukIzin()) {
            throw new BusinessException("Anda sudah mengajukan izin/tidak masuk untuk hari ini.");
        }

        presensi.setJamMasuk(currentTime);
        presensi.setStatusAbsen(hadirStatus);
        presensi.setKeterangan(null);
        presensiRepository.save(presensi);

        return new JamMasukResponse(currentTime.format(JAM_FORMATTER));
    }

    @Transactional
    public JamKeluarResponse checkOut() {
        UserAccount user = currentUserService.getCurrentUser();
        LocalDate today = epochDateConverter.currentDate();
        LocalTime currentTime = epochDateConverter.currentTime().withNano(0);

        Presensi presensi = presensiRepository
            .findByUserIdUserAndTglAbsensi(user.getIdUser(), today)
            .orElseThrow(() -> new BusinessException("Anda belum check-in hari ini."));

        if (presensi.getJamMasuk() == null) {
            throw new BusinessException("Anda belum check-in hari ini.");
        }
        if (presensi.getJamKeluar() != null) {
            throw new BusinessException("Anda sudah melakukan check-out hari ini.");
        }

        presensi.setJamKeluar(currentTime);
        presensiRepository.save(presensi);

        return new JamKeluarResponse(currentTime.format(JAM_FORMATTER));
    }

    @Transactional
    public PresensiMessageResponse abseni(AbseniRequest request) {
        if (request.getTglAbsensi() == null) {
            throw new BusinessException("tglAbsensi wajib diisi dalam epoch second.");
        }
        if (request.getKdStatus() == null) {
            throw new BusinessException("kdStatus wajib diisi.");
        }
        Integer kdStatus = requireNotNull(request.getKdStatus());
        String keterangan = sanitizeKeterangan(request.getKeterangan());

        UserAccount user = currentUserService.getCurrentUser();
        LocalDate tglAbsensi = epochDateConverter.toLocalDate(request.getTglAbsensi());
        StatusAbsen status = statusAbsenRepository
            .findById(kdStatus)
            .orElseThrow(() -> new BusinessException("Status absensi tidak ditemukan."));

        if (!status.isBisaUntukIzin()) {
            throw new BusinessException("Status tersebut tidak bisa digunakan untuk izin/tidak masuk.");
        }
        if (isKeteranganWajib(kdStatus) && (keterangan == null || keterangan.isBlank())) {
            throw new BusinessException("Keterangan wajib diisi untuk status Izin, Sakit, atau Cuti.");
        }

        Presensi presensi = presensiRepository.findByUserIdUserAndTglAbsensi(user.getIdUser(), tglAbsensi).orElse(null);
        if (presensi != null && presensi.getJamMasuk() != null) {
            throw new BusinessException("Absensi tidak dapat diajukan karena Anda sudah check-in di tanggal tersebut.");
        }

        if (presensi == null) {
            presensi = new Presensi();
            presensi.setUser(user);
            presensi.setTglAbsensi(tglAbsensi);
        }

        presensi.setJamMasuk(null);
        presensi.setJamKeluar(null);
        presensi.setStatusAbsen(status);
        presensi.setKeterangan(keterangan);
        presensiRepository.save(presensi);

        return new PresensiMessageResponse("Pengajuan absensi berhasil disimpan.");
    }

    private PresensiAdminItemResponse toAdminItem(Presensi presensi) {
        return new PresensiAdminItemResponse(
            presensi.getUser().getIdUser(),
            presensi.getUser().getNamaLengkap(),
            epochDateConverter.toEpochSecond(presensi.getTglAbsensi()),
            formatTime(presensi.getJamMasuk()),
            formatTime(presensi.getJamKeluar()),
            presensi.getStatusAbsen().getNamaStatus(),
            presensi.getKeterangan()
        );
    }

    private PresensiPegawaiItemResponse toPegawaiItem(Presensi presensi) {
        return new PresensiPegawaiItemResponse(
            epochDateConverter.toEpochSecond(presensi.getTglAbsensi()),
            formatTime(presensi.getJamMasuk()),
            formatTime(presensi.getJamKeluar()),
            presensi.getStatusAbsen().getNamaStatus(),
            presensi.getKeterangan()
        );
    }

    private String formatTime(LocalTime localTime) {
        return localTime == null ? null : localTime.format(JAM_FORMATTER);
    }

    private LocalDate[] validateRange(Long tglAwal, Long tglAkhir) {
        if (tglAwal == null || tglAkhir == null) {
            throw new BusinessException("Query parameter tglAwal dan tglAkhir wajib diisi dalam epoch second.");
        }

        LocalDate awal = epochDateConverter.toLocalDate(tglAwal);
        LocalDate akhir = epochDateConverter.toLocalDate(tglAkhir);

        if (akhir.isBefore(awal)) {
            throw new BusinessException("tglAkhir tidak boleh lebih kecil dari tglAwal.");
        }

        return new LocalDate[] { awal, akhir };
    }

    private void ensureAdminOrHrd(UserAccount actor) {
        boolean isAdmin = actor.getProfile() == UserProfile.ADMIN;
        boolean isHrd = actor.getDepartemen() != null && actor.getDepartemen().isHrd();
        if (!isAdmin && !isHrd) {
            throw new BusinessException("Hanya admin atau pegawai departemen HRD yang dapat mengakses fitur ini.");
        }
    }

    private <T> T requireNotNull(T value) {
        return Objects.requireNonNull(value);
    }

    private String safeString(String value) {
        return Objects.requireNonNullElse(value, "");
    }

    private boolean isKeteranganWajib(Integer kdStatus) {
        return kdStatus == AppConstants.STATUS_IZIN || kdStatus == AppConstants.STATUS_SAKIT || kdStatus == AppConstants.STATUS_CUTI;
    }

    private String sanitizeKeterangan(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
