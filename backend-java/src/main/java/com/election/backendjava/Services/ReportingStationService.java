package com.election.backendjava.Services;

import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportingStationService {
    private final DutchElectionTransformer transformer;

    public ReportingStationService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public ArrayList<ReportingStation> getReportingStations() {
//        return transformer.getReportingStations();
        return new ArrayList<>(getMergedReportingStations());
    }

    // Merges stations by partyName + stationName and returns a new list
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
