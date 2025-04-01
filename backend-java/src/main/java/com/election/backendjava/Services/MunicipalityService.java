package com.election.backendjava.Services;

import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

@Service
public class MunicipalityService {
    private final DutchElectionTransformer transformer;

    public MunicipalityService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }


}
