package com.election.backendjava.Services;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConstituencyService {
    private final DutchElectionTransformer transformer;

    public ConstituencyService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    public List<Constituency> getConstituencyVotes() {
        return transformer.getConstituencyVotes();
    }
}
