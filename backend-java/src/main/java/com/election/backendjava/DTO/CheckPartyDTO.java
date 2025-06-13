package com.election.backendjava.DTO;

import com.election.backendjava.Models.Constituency;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CheckPartyDTO {

    private final Map<String, List<Constituency>> constituenciesMap;
    private final String key;

    public CheckPartyDTO(Map<String, List<Constituency>> constituenciesMap, String key) {
        this.constituenciesMap = constituenciesMap;
        this.key = key;
    }

    // Add a party if it doesn't exist yet
    public void addPartyConstituencyIfNotExists(int contestIdentifier, Constituency constituency) {
        List<Constituency> constituencies = constituenciesMap.computeIfAbsent(key, k -> new ArrayList<>());

        boolean affiliationExists = constituencies.stream().anyMatch(c ->
                c.getAffiliationIdentifier() == constituency.getAffiliationIdentifier() &&
                        c.getContestName().equals(constituency.getContestName()));

        if (!affiliationExists) {
            constituencies.add(constituency);
        }
    }
}
