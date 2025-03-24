package com.election.backendjava.Services;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Election;
import com.election.backendjava.Utils.DutchElectionProcessor;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NationalService {
    private final DutchElectionTransformer transformer;

    public NationalService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    /**
     * Retreives a list of all parties with votes a different area levels (national, province, or municipality).
     *
     * @param level The level to filter results
     * @return List of parties with their total votes at the given level.
     */

    public List<Map<String, Object>> getPartiesWithVotes(String level) {
        List<Map<String, Object>> results = new ArrayList<>();
        Election election = transformer.retrieve();

        // ✅ Access the real partyMap where votes are actually stored
        Map<String, Affiliation> partyMap = transformer.getPartyMap(); // Create getter if needed

        for (Map.Entry<String, Affiliation> entry : partyMap.entrySet()) {
            Affiliation party = entry.getValue();

            Map<String, Object> data = new HashMap<>();
            data.put("partyName", party.getRegisteredName());
            data.put("votes", party.getVotesPerLevel().getOrDefault(level, 0));

            results.add(data);
        }

        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }
}