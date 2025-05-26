package com.election.backendjava.Controllers;

import com.election.backendjava.Services.ConstituencyCompareService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/compare-constituency")
public class CompareConstituencyController {

    private final ConstituencyCompareService compareService;

    public CompareConstituencyController(ConstituencyCompareService compareService) {
        this.compareService = compareService;
    }

    @GetMapping("")
    public List<Map<String, Object>> compare(
            @RequestParam String contestName,
            @RequestParam String registeredName1,
            @RequestParam String registeredName2
    ) {
        return compareService.comparePartiesInConstituency(contestName, registeredName1, registeredName2);
    }
}
