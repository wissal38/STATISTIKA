package com.ommp.statistika.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "import")
@Getter
@Setter
public class ImportRulesProperties {
    private String entity;
    private List<String> requiredFields = new ArrayList<>();
    private Map<String, String> mapping = new LinkedHashMap<>();
    private Cleaning cleaning = new Cleaning();

    @Getter
    @Setter
    public static class Cleaning {
        private boolean trimStrings = true;
        private String dateFormat = "dd/MM/yyyy";
    }
}
