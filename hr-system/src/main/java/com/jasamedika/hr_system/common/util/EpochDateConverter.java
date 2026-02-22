package com.jasamedika.hr_system.common.util;

import com.jasamedika.hr_system.common.exception.BusinessException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EpochDateConverter {

    private final ZoneId zoneId;

    public EpochDateConverter(@Value("${app.default-timezone:Asia/Jakarta}") String timezone) {
        this.zoneId = ZoneId.of(timezone);
    }

    public LocalDate toLocalDate(Long epochSecond) {
        if (epochSecond == null) {
            throw new BusinessException("Tanggal wajib diisi dalam format epoch second.");
        }
        return Instant.ofEpochSecond(epochSecond).atZone(zoneId).toLocalDate();
    }

    public long toEpochSecond(LocalDate localDate) {
        if (localDate == null) {
            throw new BusinessException("Tanggal tidak boleh kosong.");
        }
        return localDate.atStartOfDay(zoneId).toEpochSecond();
    }

    public LocalDate currentDate() {
        return LocalDate.now(zoneId);
    }

    public LocalTime currentTime() {
        return LocalTime.now(zoneId);
    }
}
