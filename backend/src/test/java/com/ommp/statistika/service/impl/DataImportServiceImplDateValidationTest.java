package com.ommp.statistika.service.impl;

import com.ommp.statistika.config.ColumnMapping;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataImportServiceImplDateValidationTest {

    @Test
    void invalidDateTextIsRejectedByDateValidator() throws Exception {
        DataImportServiceImpl service = new DataImportServiceImpl(
            Mockito.mock(EscaleRepository.class),
            Mockito.mock(PortRepository.class),
            Mockito.mock(UtilisateurRepository.class)
        );

        Method method = DataImportServiceImpl.class.getDeclaredMethod("isDateValue", String.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(service, "31/02/2026");

        assertFalse(result);
    }

    @Test
    void invalidDateTextIsTreatedAsMissingForDateColumns() throws Exception {
        DataImportServiceImpl service = new DataImportServiceImpl(
            Mockito.mock(EscaleRepository.class),
            Mockito.mock(PortRepository.class),
            Mockito.mock(UtilisateurRepository.class)
        );

        Map<String, Object> rowData = new HashMap<>();
        rowData.put("Date_Escale", "31/02/2026");

        Map<String, List<Object>> colonnesValeurs = new HashMap<>();
        Map<String, String> columnTypes = new HashMap<>();
        columnTypes.put("Date_Escale", "Date/Heure");

        Method method = DataImportServiceImpl.class.getDeclaredMethod(
            "nettoyerDonneesManquantes",
            Map.class,
            ColumnMapping.class,
            Map.class,
            Map.class,
            List.class
        );
        method.setAccessible(true);

        int replaced = (int) method.invoke(service, rowData, new ColumnMapping(), colonnesValeurs, columnTypes, List.of("Date_Escale"));

        assertTrue(replaced > 0);
        assertNull(rowData.get("Date_Escale"));
    }
}
