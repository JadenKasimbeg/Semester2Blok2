package com.election.backendjava.Controllers;


import com.election.backendjava.Services.CompareService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/compare")
public class CompareController {
    private final CompareService compareService;

    public CompareController(CompareService compareService) {
        this.compareService = compareService;
    }

    @GetMapping
    public List<Map<String, Object>> compareTwoParties(
            @RequestParam String level,
            @RequestParam String party1,
            @RequestParam String party2
    ) {
        return compareService.getTwoPartiesWithVotes(level, party1, party2);
    }
}
