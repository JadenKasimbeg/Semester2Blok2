package com.election.backendjava.Services;

import com.election.backendjava.Models.Contest;
import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContestService {
    private final DutchElectionTransformer transformer;

    public ContestService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public List<Map<String, Object>> getMunicipalitiesWithVotes(String level) {
        List<Map<String, Object>> results = new ArrayList<>();
        Map<String, Contest> contestMap = transformer.getContestMap();
        Map<String, Affiliation> partyMap = transformer.getPartyMap();

        if (contestMap == null || contestMap.isEmpty()) {
            return Collections.emptyList(); // Return an empty list if no contest data is available
        }

        for (Contest contest : contestMap.values()) {
            Map<String, Object> data = new HashMap<>();

            String partyId = contest.getPartyId();
            data.put("contestName", Optional.ofNullable(contest.getName()).orElse("Unknown Contest"));

            Affiliation affiliation = partyMap.get(partyId);

            if (affiliation != null) {
                data.put("partyName", affiliation.getRegisteredName());

                int votes = affiliation.getVotesPerLevel().getOrDefault(level, 0);
                data.put("votes", votes);
            } else {
                data.put("partyName", "Unknown Party");
                data.put("votes", 0);
            }

            results.add(data);
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }
}
