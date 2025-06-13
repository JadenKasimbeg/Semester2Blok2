package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Election;
import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Services.ReportingStationService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

/**
 * REST controller that exposes endpoints related to reporting stations.
 * Handles client requests to retrieve voting data grouped by reporting station.
 */
@RestController
@RequestMapping("/stations")
public class ReportingStationController {
    private final ReportingStationService reportingStationService;

    /**
     * Constructs the controller with the required ReportingStationService.
     *
     * @param reportingStationService the service handling business logic
     */
    public ReportingStationController(ReportingStationService reportingStationService) {
        this.reportingStationService = reportingStationService;
    }

    /**
     * Retrieves all reporting stations with votes merged by party and station name.
     *
     * @return a list of {@link ReportingStation} objects
     */
    @GetMapping("/merged")
    public ArrayList<ReportingStation> getAllReportingStations() {
        return reportingStationService.getReportingStations();
    }
}
