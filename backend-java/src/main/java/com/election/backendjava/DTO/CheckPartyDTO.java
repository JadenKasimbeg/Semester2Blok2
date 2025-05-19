package com.election.backendjava.DTO;

import com.election.backendjava.Models.Constituency;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CheckPartyDTO {

    private final Map<String, List<Constituency>> constituenciesMap;

    public CheckPartyDTO(Map<String, List<Constituency>> constituenciesMap) {
        this.constituenciesMap = constituenciesMap;
    }

    // Voegt een partij (affiliation) toe als deze nog niet bestaat
    public void addPartyConstituencyIfNotExists(int contestIdentifier, Constituency constituency) {
        List<Constituency> constituencies = constituenciesMap.computeIfAbsent(
                String.valueOf(contestIdentifier), k -> new ArrayList<>());

        // Controleer of de partij (affiliation) al in de lijst zit voor dit contest
        boolean affiliationExists = constituencies.stream().anyMatch(c ->
                c.getAffiliationIdentifier() == constituency.getAffiliationIdentifier() &&
                        c.getContestName().equals(constituency.getContestName()));

        if (!affiliationExists) {
            constituencies.add(constituency);
        }
    }
}
