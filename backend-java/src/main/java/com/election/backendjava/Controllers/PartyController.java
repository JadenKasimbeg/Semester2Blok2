package com.election.backendjava.Controllers;

import com.election.backendjava.Services.PartyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/national")
public class PartyController {

    private final PartyService nationalService;
    private final PartyService partyService;

    public PartyController(PartyService nationalService, PartyService partyService) {
        this.nationalService = nationalService;
        this.partyService = partyService;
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
}

