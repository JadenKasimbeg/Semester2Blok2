package com.election.backendjava.Services;

import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Repositories.ConstituencyRepository;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConstituencyService {

    private final ConstituencyRepository constituencyRepository;

    @Autowired
    public ConstituencyService(ConstituencyRepository constituencyRepository) {
        this.constituencyRepository = constituencyRepository;
    }

    public List<Constituency> getAllFromDb() {
        return constituencyRepository.findAll();
    }

    public List<Constituency> getByContestName(String contestName) {
        return constituencyRepository.getByContestName(contestName);
    }


    public void saveAll(List<Constituency> constituencies) {
        constituencyRepository.saveAll(constituencies);
    }

    public void save(Constituency constituency) {
        constituencyRepository.save(constituency);
    }

    // Optioneel: een initialisatie methode om data uit transformer naar DB te schrijven
    public void loadDataFromTransformerAndSave(DutchElectionTransformer transformer) {
        List<Constituency> data = transformer.getConstituencyVotes();
        saveAll(data);
    }
}
