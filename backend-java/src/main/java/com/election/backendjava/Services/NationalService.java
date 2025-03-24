package com.election.backendjava.Services;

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
        Election election = transformer.retrieve();
        List<Map<String, Object>> results = new ArrayList<>();

        Set<String> seen = new HashSet<>();

        for (var contest : election.getContests()) {
            for (var party : contest.getAffiliations()) {
                if (seen.contains(party.getRegisteredName())) continue;
                seen.add(party.getRegisteredName());

                Map<String, Object> partyData = new HashMap<>();
                partyData.put("partyName", party.getRegisteredName());
                partyData.put("votes", party.getVotesPerLevel().getOrDefault(level, 0));
                results.add(partyData);
            }
        }


//        Sort parties by highest votes first
        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());

    }
}
