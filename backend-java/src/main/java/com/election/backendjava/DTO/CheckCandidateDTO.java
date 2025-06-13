package com.election.backendjava.DTO;

import com.election.backendjava.Models.Constituency;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CheckCandidateDTO {

    private final Map<String, List<Constituency>> constituenciesMap;
    private final String key;

    public CheckCandidateDTO(Map<String, List<Constituency>> constituenciesMap, String key) {
        this.constituenciesMap = constituenciesMap;
        this.key = key;
    }

    // Voegt een kandidaat toe als deze nog niet bestaat
    public void addCandidateConstituencyIfNotExists(int contestIdentifier, Constituency constituency) {
        List<Constituency> constituencies = constituenciesMap.computeIfAbsent(key, k -> new ArrayList<>());

        // Controleer of de kandidaat (candidate) al in de lijst zit voor dit contest
        boolean candidateExists = constituencies.stream().anyMatch(c ->
                c.getCandidateIdentifier() == constituency.getCandidateIdentifier() &&
                        c.getAffiliationIdentifier() == constituency.getAffiliationIdentifier());

        if (!candidateExists) {
            constituencies.add(constituency);
        }
    }
}
