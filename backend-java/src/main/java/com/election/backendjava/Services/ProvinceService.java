package com.election.backendjava.Services;

import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProvinceService {
    private final DutchElectionTransformer transformer;

    public ProvinceService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    private static final Map<String, String> provinces = Map.ofEntries(
            Map.entry("Amsterdam", "Noord-Holland"),
            Map.entry("Haarlem", "Noord-Holland"),
            Map.entry("Den Helder", "Noord-Holland"),
            Map.entry("Rotterdam", "Zuid-Holland"),
            Map.entry("Den Haag", "Zuid-Holland"),
            Map.entry("Leiden", "Zuid-Holland"),
            Map.entry("Dordrecht", "Zuid-Holland"),
            Map.entry("Utrecht", "Utrecht"),
            Map.entry("Zwolle", "Overijssel"),
            Map.entry("Lelystad", "Flevoland"),
            Map.entry("Assen", "Drenthe"),
            Map.entry("Groningen", "Groningen"),
            Map.entry("Leeuwarden", "Friesland"),
            Map.entry("Middelburg", "Zeeland"),
            Map.entry("Tilburg", "Noord-Brabant"),
            Map.entry("’s-Hertogenbosch", "Noord-Brabant"),
            Map.entry("Nijmegen", "Gelderland"),
            Map.entry("Arnhem", "Gelderland"),
            Map.entry("Maastricht", "Limburg"),
            Map.entry("Bonaire", "Caribisch Nederland")
    );

    public Map<String, List<Map<String, Object>>> getConstituencyGroupedByProvince() {
        Map<String, List<Map<String, Object>>> provinceMap = new HashMap<>();

        for (Constituency c : transformer.getConstituencyVotes()) {
            if (c.getCandidateIdentifier() != 0) continue;  // Kandidaten stemmen negeren, alleen partij stemmen

            String rawContestName = c.getContestName().trim();
            String normalizedContestName = rawContestName.replace("’", "'");

            // checks to which province the constituency belongs
            if (!provinces.containsKey(normalizedContestName)) {
                System.out.println("Skipping unknown contestName: [" + rawContestName + "]");
                continue;
            }

            String province = provinces.get(normalizedContestName);
            String provinceKey = province + "::" + c.getElectionIdentifier();

            Map<String, Object> data = new HashMap<>();
            data.put("registeredName", c.getRegisteredName());
            data.put("affiliationIdentifier", c.getAffiliationIdentifier());
            data.put("validPartyVotes", c.getValidPartyVotes());
            data.put("contestName", normalizedContestName);
            data.put("electionIdentifier", c.getElectionIdentifier());

            // Als provincie niet bestaat in de map, voeg de stemmen samen
            provinceMap.putIfAbsent(provinceKey, new ArrayList<>());

            List<Map<String, Object>> provinceVotes = provinceMap.get(provinceKey);
            boolean partyFound = false;
            for (Map<String, Object> partyData : provinceVotes) {
                if (partyData.get("affiliationIdentifier").equals(c.getAffiliationIdentifier())) {
                    // Als partij al in de provincie bestaat, voeg de stemmen toe
                    int currentVotes = (int) partyData.get("validPartyVotes");
                    partyData.put("validPartyVotes", currentVotes + c.getValidPartyVotes());
                    partyFound = true;
                    break;
                }
            }
            // Als de partij nog niet is toegevoegd, voeg het dan toe
            if (!partyFound) {
                provinceVotes.add(data);
            }
        }
        return provinceMap;
    }

    public List<Map<String, Object>> getCandidatesByProvinceAndParty(String provinceName, Integer affiliationId) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Candidate> candidateMap = transformer.getCandidatesMap();

        for (Constituency c : transformer.getConstituencyVotes()) {

            if (c.getCandidateIdentifier() == 0) continue;
            if (affiliationId != null && affiliationId != c.getAffiliationIdentifier()) continue;
            String constituency = c.getContestName();
            if (!provinceName.equals(provinces.get(constituency))) continue;

            Map<String, Object> data = new HashMap<>();
            data.put("provinceName", provinceName);
            data.put("registeredName", c.getRegisteredName());
            data.put("candidateIdentifier", c.getCandidateIdentifier());
            data.put("validCandidateVotes", c.getValidCandidateVotes());
            data.put("affiliationId", c.getAffiliationIdentifier());

            String uniqueCandidateKey = c.getAffiliationIdentifier() + "_" + c.getCandidateIdentifier();
            Candidate candidate = candidateMap.get(uniqueCandidateKey);
            if (candidate != null) {
                data.put("firstName", candidate.getFirstName());
                data.put("lastName", candidate.getLastName());
                data.put("fullName", candidate.getFullName());
            }

            boolean candidateExists = false;
            for (Map<String, Object> existingCandidate : result) {
                if (existingCandidate.get("candidateIdentifier").equals(c.getCandidateIdentifier())) {
                    int currentVotes = (int) existingCandidate.get("validCandidateVotes");
                    existingCandidate.put("validCandidateVotes", currentVotes + c.getValidCandidateVotes());
                    candidateExists = true;
                    break;
                }
            }
            if (!candidateExists) {
                result.add(data);
            }
        }
        return result;
    }

    public Map<String, Integer> getTotalVotesPerParty() {
        List<Constituency> allVotes = transformer.getConstituencyVotes();
        Map<String, Integer> resultMap = new HashMap<>();

        for (Constituency c : allVotes) {
            if(c.getCandidateIdentifier() == 0) {
                String registeredName = c.getRegisteredName();
                int validPartyVotes = c.getValidPartyVotes();

                resultMap.put(registeredName, resultMap.getOrDefault(registeredName, 0) + validPartyVotes);
            }
        } return resultMap;
    }
}
