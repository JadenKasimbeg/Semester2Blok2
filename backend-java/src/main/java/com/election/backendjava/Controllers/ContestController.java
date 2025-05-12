package com.election.backendjava.Controllers;

import com.election.backendjava.Services.ContestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/municipal")
public class ContestController {

    private final ContestService municipalityService;
    private final ContestService contestService;

    public ContestController(ContestService municipalityService, ContestService contestService) {
        this.municipalityService = municipalityService;
        this.contestService = contestService;
    }

    // Existing endpoint to get municipal parties
    @GetMapping("/parties")
    public List<Map<String, Object>> getMunicipalParties(@RequestParam(defaultValue = "municipal") String level) {
        return municipalityService.getMunicipalitiesWithVotes(level);
    }

    // New endpoint to fetch all contests
    @GetMapping("/contests")
    public List<Map<String, Object>> getAllContests() {
        return contestService.getMunicipalitiesWithVotes("municipal");
    }
}
