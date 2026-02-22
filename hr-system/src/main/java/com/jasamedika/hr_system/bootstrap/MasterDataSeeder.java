package com.jasamedika.hr_system.bootstrap;

import com.jasamedika.hr_system.data.entity.Departemen;
import com.jasamedika.hr_system.data.entity.Jabatan;
import com.jasamedika.hr_system.data.entity.JenisKelamin;
import com.jasamedika.hr_system.data.entity.Pendidikan;
import com.jasamedika.hr_system.data.entity.StatusAbsen;
import com.jasamedika.hr_system.data.entity.UnitKerja;
import com.jasamedika.hr_system.data.repository.DepartemenRepository;
import com.jasamedika.hr_system.data.repository.JabatanRepository;
import com.jasamedika.hr_system.data.repository.JenisKelaminRepository;
import com.jasamedika.hr_system.data.repository.PendidikanRepository;
import com.jasamedika.hr_system.data.repository.StatusAbsenRepository;
import com.jasamedika.hr_system.data.repository.UnitKerjaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MasterDataSeeder implements CommandLineRunner {

    private final JabatanRepository jabatanRepository;
    private final DepartemenRepository departemenRepository;
    private final UnitKerjaRepository unitKerjaRepository;
    private final PendidikanRepository pendidikanRepository;
    private final JenisKelaminRepository jenisKelaminRepository;
    private final StatusAbsenRepository statusAbsenRepository;

    public MasterDataSeeder(
        JabatanRepository jabatanRepository,
        DepartemenRepository departemenRepository,
        UnitKerjaRepository unitKerjaRepository,
        PendidikanRepository pendidikanRepository,
        JenisKelaminRepository jenisKelaminRepository,
        StatusAbsenRepository statusAbsenRepository
    ) {
        this.jabatanRepository = jabatanRepository;
        this.departemenRepository = departemenRepository;
        this.unitKerjaRepository = unitKerjaRepository;
        this.pendidikanRepository = pendidikanRepository;
        this.jenisKelaminRepository = jenisKelaminRepository;
        this.statusAbsenRepository = statusAbsenRepository;
    }

    @Override
    public void run(String... args) {
        seedJabatan();
        seedDepartemen();
        seedUnitKerja();
        seedPendidikan();
        seedJenisKelamin();
        seedStatusAbsen();
    }

    private void seedJabatan() {
        if (jabatanRepository.count() > 0) {
            return;
        }
        jabatanRepository.save(jabatan(1, "Manager"));
        jabatanRepository.save(jabatan(2, "Supervisor"));
        jabatanRepository.save(jabatan(3, "Staff"));
        jabatanRepository.save(jabatan(4, "Admin"));
    }

    private void seedDepartemen() {
        if (departemenRepository.count() > 0) {
            return;
        }
        departemenRepository.save(departemen(1, "HRD", true));
        departemenRepository.save(departemen(2, "IT", false));
        departemenRepository.save(departemen(3, "Finance", false));
        departemenRepository.save(departemen(4, "Operations", false));
    }

    private void seedUnitKerja() {
        if (unitKerjaRepository.count() > 0) {
            return;
        }
        unitKerjaRepository.save(unitKerja(1, "Kantor Pusat"));
        unitKerjaRepository.save(unitKerja(2, "Cabang Bandung"));
        unitKerjaRepository.save(unitKerja(3, "Cabang Jakarta"));
    }

    private void seedPendidikan() {
        if (pendidikanRepository.count() > 0) {
            return;
        }
        pendidikanRepository.save(pendidikan(1, "SMA/SMK"));
        pendidikanRepository.save(pendidikan(2, "D3"));
        pendidikanRepository.save(pendidikan(3, "S1"));
        pendidikanRepository.save(pendidikan(4, "S2"));
    }

    private void seedJenisKelamin() {
        if (jenisKelaminRepository.count() > 0) {
            return;
        }
        jenisKelaminRepository.save(jenisKelamin(1, "Laki-laki"));
        jenisKelaminRepository.save(jenisKelamin(2, "Perempuan"));
    }

    private void seedStatusAbsen() {
        if (statusAbsenRepository.count() > 0) {
            return;
        }
        statusAbsenRepository.save(status(1, "Hadir", false));
        statusAbsenRepository.save(status(2, "Izin", true));
        statusAbsenRepository.save(status(3, "Sakit", true));
        statusAbsenRepository.save(status(4, "Cuti", true));
        statusAbsenRepository.save(status(5, "Tanpa Keterangan", true));
    }

    private Jabatan jabatan(int kode, String nama) {
        Jabatan data = new Jabatan();
        data.setKdJabatan(kode);
        data.setNamaJabatan(nama);
        return data;
    }

    private Departemen departemen(int kode, String nama, boolean hrd) {
        Departemen data = new Departemen();
        data.setKdDepartemen(kode);
        data.setNamaDepartemen(nama);
        data.setHrd(hrd);
        return data;
    }

    private UnitKerja unitKerja(int kode, String nama) {
        UnitKerja data = new UnitKerja();
        data.setKdUnitKerja(kode);
        data.setNamaUnitKerja(nama);
        return data;
    }

    private Pendidikan pendidikan(int kode, String nama) {
        Pendidikan data = new Pendidikan();
        data.setKdPendidikan(kode);
        data.setNamaPendidikan(nama);
        return data;
    }

    private JenisKelamin jenisKelamin(int kode, String nama) {
        JenisKelamin data = new JenisKelamin();
        data.setKdJenisKelamin(kode);
        data.setNamaJenisKelamin(nama);
        return data;
    }

    private StatusAbsen status(int kode, String nama, boolean bisaUntukIzin) {
        StatusAbsen data = new StatusAbsen();
        data.setKdStatus(kode);
        data.setNamaStatus(nama);
        data.setBisaUntukIzin(bisaUntukIzin);
        return data;
    }
}
