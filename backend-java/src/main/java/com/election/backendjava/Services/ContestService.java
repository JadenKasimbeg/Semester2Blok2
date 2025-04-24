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

        if (contestMap == null || contestMap.isEmpty()) {
            return Collections.emptyList();
        }

        for (Contest contest : contestMap.values()) {
            for (Affiliation affiliation : contest.getAffiliations()) {
                Map<String, Object> data = new HashMap<>();

                data.put("contestName", Optional.ofNullable(contest.getContestId()).orElse("Unknown Contest"));
                data.put("partyName", Optional.ofNullable(affiliation.getRegisteredName()).orElse("Unknown Party"));

                int votes = affiliation.getVotesPerLevel().getOrDefault(level, 0);
                data.put("votes", votes);

                results.add(data);
            }
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }

}
