package com.election.backendjava.Services;

import com.election.backendjava.Entities.AffiliationEntity;
import com.election.backendjava.Entities.CandidateEntity;
import com.election.backendjava.Repositories.AffiliationRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PartyService {

    private final AffiliationRepository affiliationRepository;

    public PartyService(AffiliationRepository affiliationRepository) {
        this.affiliationRepository = affiliationRepository;
    }

    public List<Map<String, Object>> getPartiesWithVotes(String level) {
        List<AffiliationEntity> parties = affiliationRepository.findAll();

        return parties.stream()
                .map(party -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("partyName", party.getRegisteredName());
                    data.put("votes", party.getVotesPerLevel().getOrDefault(level, 0));
                    data.put("id", party.getId());
                    return data;
                })
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getPartyDetails(String partyId, String search) {
        AffiliationEntity party = affiliationRepository.findById(partyId)
                .orElseThrow(() -> new IllegalArgumentException("Party not found: " + partyId));

        Map<String, Object> result = new HashMap<>();
        result.put("partyName", party.getRegisteredName());
        result.put("totalVotes", party.getVotesPerLevel().getOrDefault("national", 0));

        Map<String, Integer> groupedCandidates = new HashMap<>();
        for (CandidateEntity candidate : party.getCandidates()) {
            String first = Optional.ofNullable(candidate.getFirstName()).orElse("");
            String last = Optional.ofNullable(candidate.getLastName()).orElse("");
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
        List<AffiliationEntity> parties = affiliationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (AffiliationEntity party : parties) {
            Map<String, Object> data = new HashMap<>();
            data.put("partyName", party.getRegisteredName());

            int votes2021 = party.getVotesPerYear().getOrDefault(2021, 0);
            int votes2023 = party.getVotesPerYear().getOrDefault(2023, 0);

            data.put("votes2021", votes2021);
            data.put("votes2023", votes2023);


            result.add(data);
        }

        return result;
    }
}
