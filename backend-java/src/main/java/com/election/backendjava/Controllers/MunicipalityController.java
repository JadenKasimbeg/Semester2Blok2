package com.election.backendjava.Controllers;

import com.election.backendjava.Services.MunicipalityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/municipal")
public class MunicipalityController {

    private final MunicipalityService municipalityService;

    public MunicipalityController(MunicipalityService municipalityService) {this.municipalityService = municipalityService;}

    @GetMapping("/parties")
    public List<Map<String, Object>> getMunicipalParties(@RequestParam(defaultValue = "municipal") String level) {
        // Calling the getMunicipalParties method from the service
        return municipalityService.getMunicipalitiesWithVotes(level);
    }
}
