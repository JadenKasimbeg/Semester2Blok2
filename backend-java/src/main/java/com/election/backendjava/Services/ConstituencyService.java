package com.election.backendjava.Services;

import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConstituencyService {
    private final DutchElectionTransformer transformer;

    @Autowired
    public ConstituencyService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public List<Constituency> getConstituencyVotes() {
        return transformer.getConstituencyVotes();
    }

    public List<Map<String, Object>> getConstituencyVotesForCandidates(String contestName, Integer affiliationId) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Candidate> candidateMap = transformer.getCandidatesMap();

        for (Constituency c : transformer.getConstituencyVotes()) {

            if (c.getCandidateIdentifier() == 0) continue;
            if (contestName != null && !contestName.equals(c.getContestName())) continue;
            if (affiliationId != null && affiliationId != c.getAffiliationIdentifier()) continue;

            Map<String, Object> data = new HashMap<>();
            data.put("ContestName", c.getContestName());
            data.put("registeredName", c.getRegisteredName());
            data.put("validCandidateVotes", c.getValidCandidateVotes());
            data.put("CandidateIdentifier", c.getCandidateIdentifier());
            data.put("affiliationId", c.getAffiliationIdentifier());

            String uniqueCandidateKey = c.getAffiliationIdentifier() + "_" + c.getCandidateIdentifier();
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

    public Map<String, Integer> getTotalVotesPerParty() {
        List<Constituency> allVotes = transformer.getConstituencyVotes();
        Map<String, Integer> resultMap = new HashMap<>();

        for (Constituency c : allVotes) {
            if (c.getCandidateIdentifier() == 0) {
                String registeredName = c.getRegisteredName();
                int validPartyVotes = c.getValidPartyVotes();

                resultMap.put(registeredName, resultMap.getOrDefault(registeredName, 0) + validPartyVotes);
            }
        }
        return resultMap;
    }

    public List<String> getUniqueContestNames() {
        List<Constituency> allVotes = transformer.getConstituencyVotes();
        // HashSet zorgt dat we geen duplicaten krijgen
        Set<String> uniqueContests = new HashSet<>();
        for (Constituency c : allVotes) {
            uniqueContests.add(c.getContestName());
        }
        return new ArrayList<>(uniqueContests);
    }


}
