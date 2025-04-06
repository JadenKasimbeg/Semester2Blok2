package com.election.backendjava.Controllers;

import com.election.backendjava.Services.ContestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/municipal")
public class ContestController {

    private final ContestService municipalityService;

    public ContestController(ContestService municipalityService) {this.municipalityService = municipalityService;}

    @GetMapping("/parties")
    public List<Map<String, Object>> getMunicipalParties(@RequestParam(defaultValue = "municipal") String level) {
        // Calling the getMunicipalParties method from the service
        return municipalityService.getMunicipalitiesWithVotes(level);
    }
}
