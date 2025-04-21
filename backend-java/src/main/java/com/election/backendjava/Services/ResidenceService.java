package com.election.backendjava.Services;

import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}


