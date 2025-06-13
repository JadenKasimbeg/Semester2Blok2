package com.election.backendjava.Services;

import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Utils.DutchElectionTransformer;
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
        return new ArrayList<>(getMergedReportingStations());
    }

    /**
     * Merges reporting stations by their combination of party name and station name.
     * If multiple entries exist for the same party and station, their vote counts are aggregated.
     *
     * @return a sorted list of merged {@link ReportingStation} objects,
     *         sorted by votes (descending), then station name
     */
    public List<ReportingStation> getMergedReportingStations() {
        List<ReportingStation> mergeStation = transformer.getReportingStations();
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
        return merged.values().stream()
                .sorted(Comparator
                        .comparingInt(ReportingStation::getVotes).reversed()
                        .thenComparing(ReportingStation::getStationName))
                .collect(Collectors.toList());


    }
}
