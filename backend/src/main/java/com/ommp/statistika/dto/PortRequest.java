package com.ommp.statistika.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PortRequest {
    @NotBlank
    private String codePort;

    @NotBlank
    private String nomPort;
}
