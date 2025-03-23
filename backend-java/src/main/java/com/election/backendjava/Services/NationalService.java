package com.election.backendjava.Services;

import com.election.backendjava.Models.Election;
import com.election.backendjava.Utils.DutchElectionProcessor;
import com.election.backendjava.Utils.DutchElectionTransformer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    }
}
