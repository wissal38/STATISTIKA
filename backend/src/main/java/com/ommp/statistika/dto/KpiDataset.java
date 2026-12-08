package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KpiDataset {

    private List<String> columnNames = new ArrayList<>();
    private List<Map<String, Object>> rows = new ArrayList<>();
    private Map<String, String> columnTypes = new LinkedHashMap<>();
}
