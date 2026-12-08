package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KpiCleaningResult {

    private KpiDataset cleanedDataset;
    private List<String> cleaningLog;
    private int duplicatesRemoved;
    private Map<String, Integer> missingValuesPerColumn = new LinkedHashMap<>();
    private Map<String, Integer> outliersPerColumn = new LinkedHashMap<>();
}
