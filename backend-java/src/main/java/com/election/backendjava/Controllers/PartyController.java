package com.election.backendjava.Controllers;

import com.election.backendjava.Services.PartyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/national")
public class PartyController {

    private final PartyService nationalService;

    public PartyController(PartyService nationalService) {
        this.nationalService = nationalService;
    }

    @GetMapping("/parties")
    public List<Map<String, Object>> getParties(@RequestParam(defaultValue = "national") String level) {
        return nationalService.getPartiesWithVotes(level);
    }
}

