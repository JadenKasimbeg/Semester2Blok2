package com.election.backendjava.Controllers;

import com.election.backendjava.Services.MunicipalityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/municipal")
public class MunicipalityController {

    private final MunicipalityService municipalService;

    public MunicipalityController(MunicipalityService municipalService) {
        this.municipalService = municipalService;
    }

    @GetMapping("/parties")
    public List<Map<String, Object>> getPartiesMunicipal(@RequestParam(defaultValue = "municipal") String level) {
        return municipalService.getMunicipalParties(level);
    }
}
