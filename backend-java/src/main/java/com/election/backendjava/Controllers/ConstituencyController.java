package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Services.ConstituencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/constituency") //constituencies
public class ConstituencyController {

    private final ConstituencyService constituencyService;

    public ConstituencyController(ConstituencyService constituencyService) {
        this.constituencyService = constituencyService;
    }

    @GetMapping("")
    public List<Constituency> getAll() {
        List<Constituency> constituencyVotes = constituencyService.getConstituencyVotes();
        return constituencyService.getConstituencyVotes();
    }

    @GetMapping("/candidates")
    public List<Map<String, Object>> getVotesWithNames(
            @RequestParam(required = false) String contestName,
            @RequestParam(required = false) int affiliationId
    ) {
        return constituencyService.getConstituencyVotesForCandidates(contestName, affiliationId);
    }

    // for pie chart
    @GetMapping("/party-totals")
    public Map<String, Integer> getTotalVotesPerParty() {
        return constituencyService.getTotalVotesPerParty();
    }

    @GetMapping("/unique-constituency")
    public List<String> getUniqueContests() {
        return constituencyService.getUniqueContestNames();
    }

}
