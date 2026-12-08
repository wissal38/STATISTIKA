package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Port;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

@SpringBootTest
@TestPropertySource(locations = "classpath:application.yml")
public class PortQueryTest {

    @Autowired
    private PortRepository portRepository;

    @Test
    public void queryAllPorts() {
        List<Port> ports = portRepository.findAll();
        System.out.println("=== PORT TABLE CONTENTS ===");
        System.out.println("Total ports: " + ports.size());
        for (Port port : ports) {
            System.out.println("ID: " + port.getId() + 
                             " | code_port: " + port.getCodePort() + 
                             " | nom_port: " + port.getNomPort() +
                             " | locode: " + (port.getLocode() != null ? port.getLocode() : "NULL"));
        }
        System.out.println("===========================");
    }
}
