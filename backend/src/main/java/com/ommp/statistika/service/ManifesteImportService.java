package com.ommp.statistika.service;

import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.security.UserPrincipal;
import org.springframework.web.multipart.MultipartFile;

public interface ManifesteImportService {
    ImportResponse importManifeste(MultipartFile file, UserPrincipal principal);
}
