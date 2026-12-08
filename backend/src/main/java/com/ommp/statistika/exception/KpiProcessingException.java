package com.ommp.statistika.exception;

/**
 * Exception utilisée lorsque le fichier KPI est invalide, corrompu ou non pris en charge.
 */
public class KpiProcessingException extends Exception {

    public KpiProcessingException(String message) {
        super(message);
    }

    public KpiProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
