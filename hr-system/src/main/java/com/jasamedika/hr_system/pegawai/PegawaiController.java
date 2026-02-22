package com.jasamedika.hr_system.pegawai;

import com.jasamedika.hr_system.auth.dto.UserInfoResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboDepartemenHrdResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboDepartemenResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboJabatanResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboJenisKelaminResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboPendidikanResponse;
import com.jasamedika.hr_system.pegawai.dto.ComboUnitKerjaResponse;
import com.jasamedika.hr_system.pegawai.dto.PegawaiFormRequest;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/api/pegawai", "/pegawai"})
public class PegawaiController {

    private final PegawaiService pegawaiService;

    public PegawaiController(PegawaiService pegawaiService) {
        this.pegawaiService = pegawaiService;
    }

    @GetMapping("/combo/jabatan")
    public List<ComboJabatanResponse> comboJabatan() {
        return pegawaiService.comboJabatan();
    }

    @GetMapping("/combo/departemen")
    public List<ComboDepartemenResponse> comboDepartemen() {
        return pegawaiService.comboDepartemen();
    }

    @GetMapping("/combo/unit-kerja")
    public List<ComboUnitKerjaResponse> comboUnitKerja() {
        return pegawaiService.comboUnitKerja();
    }

    @GetMapping("/combo/pendidikan")
    public List<ComboPendidikanResponse> comboPendidikan() {
        return pegawaiService.comboPendidikan();
    }

    @GetMapping("/combo/jenis-kelamin")
    public List<ComboJenisKelaminResponse> comboJenisKelamin() {
        return pegawaiService.comboJenisKelamin();
    }

    @GetMapping("/combo/departemen-hrd")
    public List<ComboDepartemenHrdResponse> comboDepartemenHrd() {
        return pegawaiService.comboDepartemenHrd();
    }

    @GetMapping("/daftar")
    public List<UserInfoResponse> daftarPegawai() {
        return pegawaiService.daftarPegawai();
    }

    @PostMapping("/admin-tambah-pegawai")
    public UserInfoResponse adminTambahPegawai(@ModelAttribute PegawaiFormRequest request) {
        return pegawaiService.adminTambahPegawai(request);
    }

    @PostMapping("/admin-ubah-pegawai")
    public UserInfoResponse adminUbahPegawai(@ModelAttribute PegawaiFormRequest request) {
        return pegawaiService.adminUbahPegawai(request);
    }

    @PostMapping(value = "/admin-ubah-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserInfoResponse adminUbahPhoto(
        @RequestParam String idUser,
        @RequestParam(required = false) String namaFile,
        @RequestPart("files") MultipartFile files
    ) {
        return pegawaiService.adminUbahPhoto(idUser, namaFile, files);
    }

    @PostMapping(value = "/ubah-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserInfoResponse ubahPhotoSendiri(@RequestParam(required = false) String namaFile, @RequestPart("files") MultipartFile files) {
        return pegawaiService.ubahPhotoSendiri(namaFile, files);
    }
}
