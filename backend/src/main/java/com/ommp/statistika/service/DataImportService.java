package com.ommp.statistika.service;

import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.dto.RapportImport;
import com.ommp.statistika.security.UserPrincipal;
import org.springframework.web.multipart.MultipartFile;

public interface DataImportService {
    RapportImport importEscales(MultipartFile file, UserPrincipal principal);
    ImportResponse importFileWithPeriod(MultipartFile file, String dateDebut, String dateFin, UserPrincipal principal);
}
