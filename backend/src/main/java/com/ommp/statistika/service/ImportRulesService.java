package com.ommp.statistika.service;

import com.ommp.statistika.config.ImportRulesProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

@Service
public class ImportRulesService {

    private final ImportRulesProperties properties;

    public ImportRulesService(ImportRulesProperties properties) {
        this.properties = properties;
    }

    public ImportRulesProperties loadRules() {
        try {
            ClassPathResource resource = new ClassPathResource("import-cleaning-rules.yml");
            if (!resource.exists()) {
                return properties;
            }
            try (InputStream inputStream = resource.getInputStream()) {
                Yaml yaml = new Yaml();
                Map<String, Object> loaded = yaml.load(inputStream);
                if (loaded == null || !loaded.containsKey("import")) {
                    return properties;
                }
                Map<String, Object> importSection = (Map<String, Object>) loaded.get("import");
                if (importSection.containsKey("entity")) {
                    properties.setEntity(String.valueOf(importSection.get("entity")));
                }
                if (importSection.containsKey("required_fields")) {
                    properties.setRequiredFields((java.util.List<String>) importSection.get("required_fields"));
                }
                if (importSection.containsKey("mapping")) {
                    properties.setMapping((Map<String, String>) importSection.get("mapping"));
                }
                if (importSection.containsKey("cleaning")) {
                    Map<String, Object> cleaning = (Map<String, Object>) importSection.get("cleaning");
                    ImportRulesProperties.Cleaning cleaningConfig = new ImportRulesProperties.Cleaning();
                    if (cleaning.containsKey("trim_strings")) {
                        cleaningConfig.setTrimStrings(Boolean.parseBoolean(String.valueOf(cleaning.get("trim_strings"))));
                    }
                    if (cleaning.containsKey("date_format")) {
                        cleaningConfig.setDateFormat(String.valueOf(cleaning.get("date_format")));
                    }
                    properties.setCleaning(cleaningConfig);
                }
            }
        } catch (Exception ignored) {
        }
        return properties;
    }
}
