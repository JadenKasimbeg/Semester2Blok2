package com.election.backendjava.Controllers;

import com.election.backendjava.Services.PartyService;
import com.election.backendjava.Services.ResidenceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/national")
public class PartyController {

    private final PartyService nationalService;
    private final PartyService partyService;
    private final ResidenceService residenceService;

    public PartyController(PartyService nationalService, PartyService partyService, ResidenceService residenceService) {
        this.nationalService = nationalService;
        this.partyService = partyService;
        this.residenceService = residenceService;
    }

    @GetMapping("/parties")
    public List<Map<String, Object>> getParties(@RequestParam(defaultValue = "national") String level) {
        return nationalService.getPartiesWithVotes(level);
    }

    @GetMapping("/parties/{partyId}")
    public Map<String, Object> getPartyDetails(
            @PathVariable String partyId,
            @RequestParam (required = false) String search
    ) {
        return partyService.getPartyDetails(partyId, search);
    }

    @GetMapping("/residences")
    public Set<String> getResidences() {
        return residenceService.getAllResidences();
    }

    @GetMapping("/residences/{name}/votes")
    public Map<String, Integer> getVotesForResidence(@PathVariable String name) {
        return residenceService.getVotesPerPartyForResidence(name);
    }

}

    @GetMapping("/parties/votes-per-year")
    public List<Map<String, Object>> getVotesGroupedByYear() {
        return partyService.getPartyVotesByYear();
    }

}