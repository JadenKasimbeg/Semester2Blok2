package com.election.backendjava.Services;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Election;
import com.election.backendjava.Utils.DutchElectionProcessor;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PartyService {
    private final DutchElectionTransformer transformer;

    public PartyService(DutchElectionTransformer transformer) {
        this.transformer = transformer;

        try {
            DutchElectionProcessor<?> processor = new DutchElectionProcessor<>(transformer);

            String datasetPath = Objects.requireNonNull(
                    getClass().getClassLoader().getResource("DATASETS")
            ).getPath();

            processor.processResults("TK2021", datasetPath);
            processor.processResults("TK2023", datasetPath);

            System.out.println("✅ Election data loaded from: " + datasetPath);
        } catch (Exception e) {
            System.err.println("❌ Failed to load election data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Map<String, Object>> getPartiesWithVotes(String level) {
        List<Map<String, Object>> results = new ArrayList<>();
        Election election = transformer.retrieve();

        Map<String, Affiliation> partyMap = transformer.getPartyMap();

        for (Map.Entry<String, Affiliation> entry : partyMap.entrySet()) {
            Affiliation party = entry.getValue();

            Map<String, Object> data = new HashMap<>();
            data.put("partyName", party.getRegisteredName());
            data.put("votes", party.getVotesPerLevel().getOrDefault(level, 0));
            data.put("id", party.getId());

            results.add(data);
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getPartyDetails(String partyId, String search) {
        Map<String, Affiliation> partyMap = transformer.getPartyMap();
        Election election = transformer.retrieve();

        Affiliation party = partyMap.get(partyId);
        if (party == null) {
            throw new IllegalArgumentException("Party not found: " + partyId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("partyName", party.getRegisteredName());
        result.put("totalVotes", party.getVotesPerLevel().getOrDefault("national", 0));

        Map<String, Integer> groupedCandidates = new HashMap<>();
        for (var candidate : party.getCandidates()) {
            String first = candidate.getFirstName() != null ? candidate.getFirstName() : "";
            String last = candidate.getLastName() != null ? candidate.getLastName() : "";
            String fullName = (first + " " + last).trim();

            if (search != null && !search.isEmpty() &&
                    !fullName.toLowerCase().contains(search.toLowerCase())) {
                continue;
            }

            groupedCandidates.put(fullName,
                    groupedCandidates.getOrDefault(fullName, 0) + candidate.getVotes());
        }

        List<Map<String, Object>> candidates = groupedCandidates.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> candidateMap = new HashMap<>();
                    candidateMap.put("name", entry.getKey());
                    candidateMap.put("votes", entry.getValue());
                    return candidateMap;
                })
                .sorted((a, b) -> ((Integer) b.get("votes")).compareTo((Integer) a.get("votes")))
                .collect(Collectors.toList());

        result.put("candidates", candidates);
        return result;
    }

    public List<Map<String, Object>> getPartyVotesByYear() {
        Map<String, Affiliation> partyMap = transformer.getPartyMap();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Affiliation party : partyMap.values()) {
            Map<String, Object> data = new HashMap<>();
            data.put("partyName", party.getRegisteredName());

            int votes2023 = party.getVotesPerYear().getOrDefault(2023, 0);
            int votes2021 = party.getVotesPerYear().getOrDefault(2021, 0);


            data.put("votes2021", votes2021);
            data.put("votes2023", votes2023);

            result.add(data);
        }

        return result;
    }
}