package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Services.ConstituencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/constituency")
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
    public List<Map<String, Object>> getVotesWithNames() {
        return constituencyService.getConstituencyVotesForCandidates();
    }

}
