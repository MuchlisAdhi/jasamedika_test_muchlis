package com.jasamedika.hr_system.common.util;

import com.jasamedika.hr_system.auth.dto.UserInfoResponse;
import com.jasamedika.hr_system.data.entity.UserAccount;
import org.springframework.stereotype.Component;

@Component
public class UserInfoMapper {

    private final EpochDateConverter epochDateConverter;

    public UserInfoMapper(EpochDateConverter epochDateConverter) {
        this.epochDateConverter = epochDateConverter;
    }

    public UserInfoResponse toResponse(UserAccount user) {
        return new UserInfoResponse(
            user.getProfile().name(),
            user.getIdUser(),
            user.getNamaLengkap(),
            user.getTempatLahir(),
            epochDateConverter.toEpochSecond(user.getTanggalLahir()),
            user.getEmail(),
            "***",
            user.getNikUser(),
            user.getJabatan() == null ? null : user.getJabatan().getKdJabatan(),
            user.getJabatan() == null ? null : user.getJabatan().getNamaJabatan(),
            user.getDepartemen() == null ? null : user.getDepartemen().getKdDepartemen(),
            user.getDepartemen() == null ? null : user.getDepartemen().getNamaDepartemen(),
            user.getUnitKerja() == null ? null : user.getUnitKerja().getKdUnitKerja(),
            user.getUnitKerja() == null ? null : user.getUnitKerja().getNamaUnitKerja(),
            user.getJenisKelamin() == null ? null : user.getJenisKelamin().getKdJenisKelamin(),
            user.getJenisKelamin() == null ? null : user.getJenisKelamin().getNamaJenisKelamin(),
            user.getPendidikan() == null ? null : user.getPendidikan().getKdPendidikan(),
            user.getPendidikan() == null ? null : user.getPendidikan().getNamaPendidikan(),
            user.getPhoto()
        );
    }
}
