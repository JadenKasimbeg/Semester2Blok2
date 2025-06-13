package com.election.backendjava.Services;

import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for retrieving and processing reporting station data.
 * Includes logic for merging stations based on party and station name,
 * using data provided by the {@link DutchElectionTransformer}.
 */
@Service
public class ReportingStationService {

    private static final Logger logger = LoggerFactory.getLogger(ReportingStationService.class);

    private final DutchElectionTransformer transformer;

    /**
     * Constructs a ReportingStationService with a given transformer.
     *
     * @param transformer utility class for reading and transforming election data
     */
    public ReportingStationService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    /**
     * Retrieves a list of reporting stations, with duplicates merged by party and station name.
     *
     * @return a list of merged {@link ReportingStation} objects
     */
    public ArrayList<ReportingStation> getReportingStations() {
        try {
        logger.info("Called getReportingStations()");
        ArrayList<ReportingStation> result = new ArrayList<>(getMergedReportingStations());
        logger.info("Returning {} merged reporting stations", result.size());
        return result;
        } catch (Exception e) {
            logger.error("Error while getting reporting stations", e);
            throw new RuntimeException("Unable to fetch reporting stations");
        }
    }

    /**
     * Merges reporting stations by their combination of party name and station name.
     * If multiple entries exist for the same party and station, their vote counts are aggregated.
     *
     * @return a sorted list of merged {@link ReportingStation} objects,
     *         sorted by votes (descending), then station name
     */
    public List<ReportingStation> getMergedReportingStations() {
        try {
        logger.debug("Called getMergedReportingStations()");
        List<ReportingStation> mergeStation = transformer.getReportingStations();
        logger.debug("Loaded {} stations from transformer", mergeStation.size());

        Map<String, ReportingStation> merged = new HashMap<>();

        for (ReportingStation station : mergeStation) {
            String key = station.getPartyName() + station.getStationName();

            if (merged.containsKey(key)) {
                ReportingStation finalStation = merged.get(key);
                finalStation.setVotes(finalStation.getVotes() + station.getVotes());
            } else {
                merged.put(key, new ReportingStation(
                        station.getStationId(),
                        station.getPartyId(),
                        station.getStationName(),
                        station.getZipcode(),
                        station.getPartyName(),
                        station.getVotes(),
                        station.getmunicipality(),
                        station.getElectionId()
                ));
            }
        }

        logger.info("Merged station list contains {} entries", merged.size());

        return merged.values().stream()
                .sorted(Comparator
                        .comparingInt(ReportingStation::getVotes).reversed()
                        .thenComparing(ReportingStation::getStationName))
                .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error while merging reporting stations", e);
            throw new RuntimeException("Failed to merge reporting station data");
        }
    }
}
