package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Services.ConstituencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/constituency")
public class ConstituencyController {

    private final ConstituencyService constituencyService;

    @Autowired
    public ConstituencyController(ConstituencyService constituencyService) {
        this.constituencyService = constituencyService;
    }

    @GetMapping("")
    public List<Constituency> getAll() {
        return constituencyService.getAllFromDb();
    }

    @GetMapping("/contest/{contestName}")
    public List<Constituency> getByContest(@PathVariable String contestName) {
        return constituencyService.getByContestName(contestName);
    }

}
