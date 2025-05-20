package com.election.backendjava.Services;

import com.election.backendjava.Models.Constituency;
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

    public List<Map<String, Object>> getMunicipalityVotesForCandidates(String contestName, Integer affiliationId) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Candidate> candidateMap = transformer.getCandidatesMap();

        for (Contest c : transformer.getMunicipalityVotes()) {

            if (c.getCandidateId() == 0) continue;
            if (contestName != null && !contestName.equals(c.getContestName())) continue;
            if (affiliationId != null && affiliationId != c.getAffiliationIdentifier()) continue;

            Map<String, Object> data = new HashMap<>();
            data.put("ContestName", c.getContestName());
            data.put("registeredName", c.getPartyName());
            data.put("validCandidateVotes", c.getValidCandidateVotes());
            data.put("CandidateIdentifier", c.getCandidateId());
            data.put("affiliationId", c.getAffiliationIdentifier());

            String uniqueCandidateKey = c.getAffiliationIdentifier() + "_" + c.getCandidateId();
            Candidate candidate = candidateMap.get(uniqueCandidateKey);
            if (candidate != null) {
                data.put("firstName", candidate.getFirstName());
                data.put("lastName", candidate.getLastName());
                data.put("fullName", candidate.getFullName());
            }

            result.add(data);
        }
        return result;
    }

}
