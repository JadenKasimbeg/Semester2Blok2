package com.election.backendjava.Services;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Models.Contest;
import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ContestService {
    private final DutchElectionTransformer transformer;

    public ContestService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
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

        // Store total votes per party name
        Map<String, Integer> partyVotes = new HashMap<>();
        // Store one affiliationIdentifier per party name
        Map<String, String> partyToAffiliationId = new HashMap<>();

        for (Contest contest : contestMap.values()) {
            for (Affiliation affiliation : contest.getAffiliations()) {
                Map<String, Integer> votesPerLevel = affiliation.getVotesPerLevel();
                Integer votes = votesPerLevel.get(municipality);
                if (votes != null) {
                    String partyName = affiliation.getRegisteredName();

                    // Add to total votes
                    partyVotes.merge(partyName, votes, Integer::sum);

                    // Save affiliationIdentifier if not already saved
                    partyToAffiliationId.putIfAbsent(partyName, affiliation.getId()); // or getAffiliationIdentifier()
                }
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : partyVotes.entrySet()) {
            Map<String, Object> data = new HashMap<>();
            data.put("partyName", entry.getKey());
            data.put("votes", entry.getValue());

            // Include affiliationIdentifier
            String affiliationId = partyToAffiliationId.get(entry.getKey());
            if (affiliationId != null) {
                data.put("affiliationIdentifier", affiliationId);
            }

            results.add(data);
        }

        // Sort descending by votes
        results.sort((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")));

        return results;
    }



    public List<Map<String, Object>> getAggregatedMunicipalVotes(String level) {
        // This method gets raw data from your existing method
        List<Map<String, Object>> rawVotes = getVotesByMunicipality(level);

        Map<String, Integer> votesSum = new HashMap<>();
        Map<String, String> partyNames = new HashMap<>();


        for (Map<String, Object> vote : rawVotes) {

            String party = (String) vote.get("partyName");
            Integer votes = (Integer) vote.get("votes");

            if (party == null || votes == null) {
                continue;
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

    public List<Map<String, Object>> getMunicipalityVotesForCandidates(String municipalityName, Integer affiliationId) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Candidate> candidateMap = transformer.getCandidatesMap(); // from transformer

        for (Contest c : transformer.getContestMap().values()) {
            if (c.getCandidateIdentifier() == 0) continue;

            if (municipalityName != null && !municipalityName.equalsIgnoreCase(c.getMunicipalityName())) continue;
            if (affiliationId != null && affiliationId != c.getAffiliationIdentifier()) continue;

            Map<String, Object> data = new HashMap<>();
            data.put("ContestName", c.getContestName());
            data.put("registeredName", c.getPartyName());
            data.put("validCandidateVotes", c.getValidCandidateVotes());
            data.put("CandidateIdentifier", c.getCandidateIdentifier());
            data.put("affiliationId", c.getAffiliationIdentifier());

            String key = c.getAffiliationIdentifier() + "_" + c.getCandidateIdentifier();
            Candidate candidate = candidateMap.get(key);
            if (candidate != null) {
                data.put("firstName", candidate.getFirstName());
                data.put("lastName", candidate.getLastName());
                data.put("fullName", candidate.getFullName());
            }

            result.add(data);
        }
        return result;
    }

    public Map<String, Integer> getTotalVotesPerParty() {
        System.out.println("in tis");
        List<Contest> allVotes = transformer.getMunicipalityVotes();
        Map<String, Integer> resultMap = new HashMap<>();

        for (Contest c : allVotes) {
            if(c.getCandidateIdentifier() == 0) {
                String registeredName = c.getPartyName();
                int validPartyVotes = c.getValidPartyVotes();

                resultMap.put(registeredName, resultMap.getOrDefault(registeredName, 0) + validPartyVotes);
            }
        } return resultMap;
    }
}
