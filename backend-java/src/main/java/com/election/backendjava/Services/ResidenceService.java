package com.election.backendjava.Services;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class ResidenceService {
    private final DutchElectionTransformer transformer;

    @Autowired
    public ResidenceService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public Set<String> getAllResidences() {
        return transformer.getResidences();
    }

    public Map<String, Integer> getVotesPerPartyForResidence(String name) {
        Map<String, Integer> results = new HashMap<>();

        for (Affiliation party : transformer.getPartyMap().values()) {
            Integer votes = party.getVotesPerLevel().get(name);
            if (votes != null && votes > 0) {
                results.put(party.getRegisteredName(), votes);
            }
        }

        return results;
    }


}


