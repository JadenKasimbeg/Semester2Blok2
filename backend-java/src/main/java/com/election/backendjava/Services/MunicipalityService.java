package com.election.backendjava.Services;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Election;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MunicipalityService {
    private final DutchElectionTransformer transformer;

    public MunicipalityService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public List<Map<String, Object>> getMunicipalParties(String level) {
        List<Map<String, Object>> results = new ArrayList<>();
        Election election = transformer.retrieve();

        Map<String, Affiliation> partyMap = transformer.getPartyMap();

        for (Map.Entry<String, Affiliation> entry : partyMap.entrySet()) {
            Affiliation party = entry.getValue();

            Map<String, Object> data = new HashMap<>();
            data.put("partyName", party.getRegisteredName());
            data.put("votes", party.getVotesPerLevel().getOrDefault(level, 0));
            data.put("contests", party.getContestIds());
            data.put("candidateVotes", party.getCandidateVotes());

            results.add(data);
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }
}
