package com.election.backendjava.Models;

import java.util.*;

public class Contest {
    private String contestId;
    private String name;
    private List<Affiliation> affiliations = new ArrayList<>();

    public Contest(String contestId, String name) {
        this.contestId = contestId;
        this.name = name;
    }

    public void addAffiliation(Affiliation affiliation) {
        affiliations.add(affiliation);
    }

    public List<Affiliation> getAffiliations() {
        return affiliations;
    }
}
