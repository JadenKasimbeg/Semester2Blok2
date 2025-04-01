package com.election.backendjava.Services;

import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MunicipalityService {
    private final DutchElectionTransformer transformer;

    public MunicipalityService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public List<Map<String, Object>> getMunicipalParties(String level) {
        return transformer.getMunicipalParties(level);
    }


}
