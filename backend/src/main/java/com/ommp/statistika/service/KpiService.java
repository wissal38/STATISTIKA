package com.ommp.statistika.service;

import com.ommp.statistika.dto.KpiResult;
import java.time.LocalDate;

public interface KpiService {
    KpiResult calculateKpis(LocalDate startDate, LocalDate endDate);
}
