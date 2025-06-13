package com.election.backendjava.Controllers;

import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Services.ReportingStationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

/**
 * REST controller that exposes endpoints related to reporting stations.
 * Handles client requests to retrieve voting data grouped by reporting station.
 */
@RestController
@RequestMapping("/stations")
public class ReportingStationController {

    private static final Logger logger = LoggerFactory.getLogger(ReportingStationController.class);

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
        logger.info("GET /stations/merged called");
        ArrayList<ReportingStation> result = reportingStationService.getReportingStations();
        logger.info("Returned {} reporting stations", result.size());
        return result;
    }
}
