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

    public List<Map<String, Object>> getMunicipalitiesWithVotes(String municipality) {
        List<Map<String, Object>> results = new ArrayList<>();
        Map<String, Contest> contestMap = transformer.getContestMap();

        if (contestMap == null || contestMap.isEmpty()) {
            return Collections.emptyList();
        }

        // Iterate all contests and their affiliations
        for (Contest contest : contestMap.values()) {
            for (Affiliation affiliation : contest.getAffiliations()) {
                Map<String, Integer> votesPerLevel = affiliation.getVotesPerLevel();

                // Only proceed if this affiliation has votes for the requested municipality
                if (votesPerLevel.containsKey(municipality)) {
                    Map<String, Object> data = new HashMap<>();

                    data.put("contestName", Optional.ofNullable(contest.getContestId()).orElse("Unknown Contest"));
                    data.put("partyName", Optional.ofNullable(affiliation.getRegisteredName()).orElse("Unknown Party"));
                    data.put("votes", votesPerLevel.get(municipality));

                    // Add municipalityName key to use for aggregation
                    data.put("municipalityName", municipality);

                    results.add(data);
                }
            }
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }


    public List<String> getAllMunicipalities() {
        Map<String, Contest> contestMap = transformer.getContestMap();
        if (contestMap == null || contestMap.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> municipalities = new HashSet<>();
        for (Contest contest : contestMap.values()) {
            for (Affiliation affiliation : contest.getAffiliations()) {
                municipalities.addAll(affiliation.getVotesPerLevel().keySet());
            }
        }
        return new ArrayList<>(municipalities);
    }

    public List<Map<String, Object>> getVotesByMunicipality(String municipality) {
        if (municipality == null || municipality.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, Contest> contestMap = transformer.getContestMap();
        if (contestMap == null || contestMap.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, Integer> partyVotes = new HashMap<>();

        for (Contest contest : contestMap.values()) {
            for (Affiliation affiliation : contest.getAffiliations()) {
                Map<String, Integer> votesPerLevel = affiliation.getVotesPerLevel();
                Integer votes = votesPerLevel.get(municipality);
                if (votes != null) {
                    partyVotes.merge(affiliation.getRegisteredName(), votes, Integer::sum);
                }
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : partyVotes.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("partyName", entry.getKey());
            data.put("votes", entry.getValue());
            results.add(data);
        }

        results.sort((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")));

        return results;
    }


    public List<Map<String, Object>> getAggregatedMunicipalVotes(String level) {
        // This method gets raw data from your existing method (for example)
        List<Map<String, Object>> rawVotes = getMunicipalitiesWithVotes(level); // your existing method

        Map<String, Integer> votesSum = new HashMap<>();
        Map<String, String> partyNames = new HashMap<>();


        for (Map<String, Object> vote : rawVotes) {

            String party = (String) vote.get("partyName");
            Integer votes = (Integer) vote.get("votes");  // or cast accordingly

            if (party == null || votes == null) {
                continue; // skip invalid entries
            }

            String key = "::" + party;
            votesSum.merge(key, votes, Integer::sum);
            partyNames.put(key, party);

        }

        List<Map<String, Object>> aggregatedResults = new ArrayList<>();
        for (String key : votesSum.keySet()) {
            Map<String, Object> aggregatedEntry = new HashMap<>();

            aggregatedEntry.put("partyName", partyNames.get(key));
            aggregatedEntry.put("votes", votesSum.get(key));
            aggregatedResults.add(aggregatedEntry);
        }

        return aggregatedResults;
    }




}
