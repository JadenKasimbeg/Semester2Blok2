package com.election.backendjava.Services;
import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConstituencyCompareService {

    private final ConstituencyService constituencyService;
    private final DutchElectionTransformer dutchElectionTransformer;

    @Autowired
    public ConstituencyCompareService(ConstituencyService constituencyService, DutchElectionTransformer transformer) {
        this.constituencyService = constituencyService;
        this.dutchElectionTransformer = new DutchElectionTransformer();
    }

    public List<Map<String, Object>> comparePartiesInConstituency(String contestName, String registeredName1, String registeredName2) {
        List<Constituency> allVotes = constituencyService.getConstituencyVotes();
        Map<String, Candidate> candidateMap = dutchElectionTransformer.getCandidatesMap();

        Map<String, Map<String, Object>> result = new HashMap<>();

        for(Constituency constituency : allVotes) {
            String registeredName = constituency.getRegisteredName();
            if(!constituency.getContestName().equalsIgnoreCase(contestName)) continue;
            if (!registeredName.equalsIgnoreCase(registeredName1) && !registeredName.equalsIgnoreCase(registeredName2)) continue;

            String key = registeredName;

            result.putIfAbsent(key, new HashMap<>() {{
                put("registeredName", registeredName);
                put("contestName", contestName);
                put("validPartyVotes", 0);
                put("validCandidateVotes", 0);
                put("totalVotes", 0);
                put("candidates", new ArrayList<Map<String, Object>>());
            }});

            Map<String, Object> partyData = result.get(key);

            if (constituency.getCandidateIdentifier() == 0) {
                // partijstemmen
                int partyVotes = (int) partyData.get("validPartyVotes");
                partyData.put("validPartyVotes", partyVotes + constituency.getValidPartyVotes());
            } else {
                // kandidaatstemmen
                int candVotes = (int) partyData.get("validCandidateVotes");
                partyData.put("validCandidateVotes", candVotes + constituency.getValidCandidateVotes());

                Map<String, Object> candidateData = new HashMap<>();
                candidateData.put("candidateIdentifier", constituency.getCandidateIdentifier());
                candidateData.put("validCandidateVotes", constituency.getValidCandidateVotes());

                String uniqueKey = constituency.getAffiliationIdentifier() + "_" + constituency.getCandidateIdentifier();
                Candidate candidate = candidateMap.get(uniqueKey);
                if (candidate != null) {
                    candidateData.put("firstName", candidate.getFirstName());
                    candidateData.put("lastName", candidate.getLastName());
                    candidateData.put("fullName", candidate.getFullName());
                }

                List<Map<String, Object>> candidateList = (List<Map<String, Object>>) partyData.get("candidates");
                candidateList.add(candidateData);
            }

            // totaal
            int totalVotes = (int) partyData.get("validPartyVotes") + (int) partyData.get("validCandidateVotes");
            partyData.put("totalVotes", totalVotes);
        }

        return new ArrayList<>(result.values());
    }
}