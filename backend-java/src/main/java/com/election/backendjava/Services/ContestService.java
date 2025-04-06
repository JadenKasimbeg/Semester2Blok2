package com.election.backendjava.Services;

import com.election.backendjava.Models.Contest;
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
            return Collections.emptyList(); // Return an empty list if no data
        }

        for (Contest contest : contestMap.values()) {
            Map<String, Object> data = new HashMap<>();

            // Add default values to avoid nulls and empty fields
            data.put("contestId", Optional.ofNullable(contest.getContestId()).orElse("Unknown Contest"));
            data.put("contestName", Optional.ofNullable(contest.getName()).orElse("Unknown Contest"));
            data.put("partyName", Optional.ofNullable(contest.getPartyName()).orElse("Unknown Party"));
            data.put("votes", Optional.of(contest.getVotesForLevel(level)).orElse(0));
            data.put("candidateId", Optional.ofNullable(contest.getCandidateId()).orElse("Unknown Candidate"));

            results.add(data);
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }

}
