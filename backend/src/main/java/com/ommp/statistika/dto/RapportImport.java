package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RapportImport {
    private int totalLignes;
    private int importees;
    private int rejetees;
    private List<ErreurLigne> erreurs = new ArrayList<>();
    private List<AnomalieImport> anomalies = new ArrayList<>();
}
