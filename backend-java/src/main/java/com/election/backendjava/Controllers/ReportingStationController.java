package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Election;
import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Services.ReportingStationService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/stations")
public class ReportingStationController {
    private final ReportingStationService reportingStationService;

    public ReportingStationController(ReportingStationService reportingStationService) {
        this.reportingStationService = reportingStationService;
    }

    @GetMapping()
    public ArrayList<ReportingStation> getAllReportingStations() {
        return reportingStationService.getReportingStations();
    }
}
