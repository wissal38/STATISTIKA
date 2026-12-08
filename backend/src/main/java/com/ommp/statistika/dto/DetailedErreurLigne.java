package com.ommp.statistika.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetailedErreurLigne {
    private int numeroLigne;
    private String message;
    private String champ; // optional specific field in error
    private Object valeur; // optional value that caused the issue
    private Map<String, Object> rowData; // full row data for debugging
    private String code; // optional error code/category
}
