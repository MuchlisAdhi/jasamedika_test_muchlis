package com.jasamedika.hr_system.presensi;

import com.jasamedika.hr_system.presensi.dto.AbseniRequest;
import com.jasamedika.hr_system.presensi.dto.JamKeluarResponse;
import com.jasamedika.hr_system.presensi.dto.JamMasukResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiAdminItemResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiMessageResponse;
import com.jasamedika.hr_system.presensi.dto.PresensiPegawaiItemResponse;
import com.jasamedika.hr_system.presensi.dto.StatusAbsenComboResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/presensi", "/presensi"})
public class PresensiController {

    private final PresensiService presensiService;

    public PresensiController(PresensiService presensiService) {
        this.presensiService = presensiService;
    }

    @GetMapping("/combo/status-absen")
    public List<StatusAbsenComboResponse> comboStatusAbsen(@RequestParam Long tglAwal, @RequestParam Long tglAkhir) {
        return presensiService.comboStatusAbsen(tglAwal, tglAkhir);
    }

    @GetMapping("/daftar/admin")
    public List<PresensiAdminItemResponse> daftarAdmin(@RequestParam Long tglAwal, @RequestParam Long tglAkhir) {
        return presensiService.daftarAdmin(tglAwal, tglAkhir);
    }

    @GetMapping("/daftar/pegawai")
    public List<PresensiPegawaiItemResponse> daftarPegawai(@RequestParam Long tglAwal, @RequestParam Long tglAkhir) {
        return presensiService.daftarPegawai(tglAwal, tglAkhir);
    }

    @GetMapping("/in")
    public JamMasukResponse checkIn() {
        return presensiService.checkIn();
    }

    @GetMapping("/out")
    public JamKeluarResponse checkOut() {
        return presensiService.checkOut();
    }

    @PostMapping("/abseni")
    public PresensiMessageResponse abseni(@ModelAttribute AbseniRequest request) {
        return presensiService.abseni(request);
    }
}
