package com.election.backendjava.Services;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CompareService {
    private final PartyService partyService;

    public CompareService(PartyService partyService) {
        this.partyService = partyService;
    }

    public List<Map<String, Object>> getTwoPartiesWithVotes(String level, String partyName1, String partyName2) {
        List<Map<String, Object>> allParties = partyService.getPartiesWithVotes(level);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> party : allParties) {
            String name = (String) party.get("partyName");

            if (name.equalsIgnoreCase(partyName1) || name.equalsIgnoreCase(partyName2)) {
                String partyId = (String) party.get("id");

                // 🟢 Get full details including candidates
                Map<String, Object> fullDetails = partyService.getPartyDetails(partyId, null);
                fullDetails.put("id", partyId); // Make sure ID is kept
                result.add(fullDetails);
            }
        }

        return result;
    }

}
