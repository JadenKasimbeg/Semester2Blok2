package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Services.ProvinceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/province")
public class ProvinceController {

    private final ProvinceService provinceService;

    public ProvinceController(ProvinceService provinceService) {
        this.provinceService = provinceService;
    }

    @GetMapping("/votes")
    public Map<String, List<Map<String, Object>>> getVotesGroupedByProvince() {
        return provinceService.getConstituencyGroupedByProvince();
    }

    @GetMapping("/candidates")
    public List<Map<String, Object>> getCandidatesByProvinceAndParty(
            @RequestParam String province,
            @RequestParam Integer affiliationId
    ) {
        return provinceService.getCandidatesByProvinceAndParty(province, affiliationId);
    }

    @GetMapping("/party-totals")
    public Map<String, Integer> getPartyTotals() {
        return provinceService.getTotalVotesPerParty();
    }
}
