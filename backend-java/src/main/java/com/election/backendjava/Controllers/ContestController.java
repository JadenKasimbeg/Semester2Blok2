package com.election.backendjava.Controllers;

import com.election.backendjava.Services.ContestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/municipal")
public class ContestController {

    private final ContestService contestService;

    public ContestController(ContestService contestService) {
        this.contestService = contestService;
    }

    @GetMapping("/parties")
    public List<Map<String, Object>> getMunicipalParties(@RequestParam String municipality) {
        return contestService.getAggregatedMunicipalVotes(municipality);
    }

    // New endpoint to get all municipalities for dropdown list
    @GetMapping("/all")
    public List<String> getAllMunicipalities() {
        return contestService.getAllMunicipalities();
    }

    // New endpoint to get votes for a selected municipality
    @GetMapping("/search")
    public List<Map<String, Object>> getVotesByMunicipality(@RequestParam String municipality) {
        return contestService.getVotesByMunicipality(municipality);
    }
}
