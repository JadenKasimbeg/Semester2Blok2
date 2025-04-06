package com.election.backendjava.Services;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Municipality;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MunicipalityService {
    private final DutchElectionTransformer transformer;

    public MunicipalityService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    /**
     * Retrieves a list of all municipalities with votes at a different level (e.g., municipal level).
     *
     * @param level The level to filter results (municipality, province, national).
     * @return List of municipalities with their total votes at the given level.
     */
    public List<Map<String, Object>> getMunicipalitiesWithVotes(String level) {
        List<Map<String, Object>> results = new ArrayList<>();
        Map<String, Municipality> municipalityMap = transformer.getMunicipalityMap(); // Create getter if needed

        // Iterate through each municipality and gather the data
        for (Map.Entry<String, Municipality> entry : municipalityMap.entrySet()) {
            Municipality municipality = entry.getValue();

            Map<String, Object> data = new HashMap<>();
            data.put("contestId", municipality.getContestId());
            data.put("partyName", municipality.getPartyName());
            data.put("votes", municipality.getVotesForLevel(level)); // Assuming there is a method to get votes per level
            data.put("candidateId", municipality.getCandidateId());

            results.add(data);
        }


        // Sort results based on votes in descending order
        return results.stream()
                .sorted((a, b) -> Integer.compare((int) b.get("votes"), (int) a.get("votes")))
                .collect(Collectors.toList());
    }
}
