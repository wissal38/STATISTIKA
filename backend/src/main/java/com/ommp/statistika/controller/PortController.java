package com.ommp.statistika.controller;

import com.ommp.statistika.entity.Port;
import com.ommp.statistika.repository.PortRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ports")
public class PortController {

    private final PortRepository portRepository;

    public PortController(PortRepository portRepository) {
        this.portRepository = portRepository;
    }

    @GetMapping
    public List<Port> getAllPorts() {
        return portRepository.findAll();
    }
}
