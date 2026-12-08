package com.ommp.statistika.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PassagerVehiculeRequest {

    @NotBlank
    private String portCode;

    @NotNull
    private Integer nbrePassagers;

    @NotNull
    private Integer nbreVehicules;

    @NotNull
    private Integer nbreMotos;

    @NotBlank
    private String typePassager;

    public String getPortCode() {
        return portCode;
    }

    public void setPortCode(String portCode) {
        this.portCode = portCode;
    }

    public Integer getNbrePassagers() {
        return nbrePassagers;
    }

    public void setNbrePassagers(Integer nbrePassagers) {
        this.nbrePassagers = nbrePassagers;
    }

    public Integer getNbreVehicules() {
        return nbreVehicules;
    }

    public void setNbreVehicules(Integer nbreVehicules) {
        this.nbreVehicules = nbreVehicules;
    }

    public Integer getNbreMotos() {
        return nbreMotos;
    }

    public void setNbreMotos(Integer nbreMotos) {
        this.nbreMotos = nbreMotos;
    }

    public String getTypePassager() {
        return typePassager;
    }

    public void setTypePassager(String typePassager) {
        this.typePassager = typePassager;
    }
}
