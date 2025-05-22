package com.election.backendjava.Controllers;

import com.election.backendjava.Services.ContestService;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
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

    // Endpoint to get all municipalities for dropdown list
    @GetMapping("/all")
    public List<String> getAllMunicipalities() {
        return contestService.getAllMunicipalities();
    }

    // Endpoint to get votes for a selected municipality
    @GetMapping("/search")
    public List<Map<String, Object>> getVotesByMunicipality(
            @RequestParam String municipality,
            @RequestParam(required = false, defaultValue = "highlow") String sort) {

        List<Map<String, Object>> votes = contestService.getVotesByMunicipality(municipality);

        switch (sort.toLowerCase()) {
            case "lowhigh":
                votes.sort(Comparator.comparing(v -> (Integer) v.get("votes")));
                break;
            case "az":
                votes.sort(Comparator.comparing(v -> (String) v.get("partyName")));
                break;
            case "za":
                votes.sort(Comparator.comparing((Map<String, Object> v) -> (String) v.get("partyName")).reversed());
                break;
            case "highlow":
            default:
                votes.sort(Comparator.comparing((Map<String, Object> v) -> (Integer) v.get("votes")).reversed());
                break;
        }

        return votes;
    }

    @GetMapping("/candidates")
    public List<Map<String, Object>> getVotesWithNames(
            @RequestParam String municipality,
            @RequestParam int affiliationId
    ) {
        return contestService.getMunicipalityVotesForCandidates(municipality, affiliationId);
    }

    @GetMapping("/party-totals")
    public Map<String, Integer> getTotalVotesPerParty() {
        return contestService.getTotalVotesPerParty();
    }


}
