package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnomalieImport {
    private int numeroLigne;
    private String champ;
    private String message;
}
