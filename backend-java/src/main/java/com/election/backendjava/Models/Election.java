package com.election.backendjava.Models;

import java.util.*;

public class Election {
    private String electionId;
    private String name;
    private String category;
    private String date;

    private List<Contest> contests = new ArrayList<>();

    public Election() {}

    public Election(String electionId, String name, String category, String date) {
        this.electionId = electionId;
        this.name = name;
        this.category = category;
        this.date = date;
    }

    public void addContest(Contest contest) {
        contests.add(contest);
    }

    public List<Contest> getContests() {
        return contests;
    }

    public String getElectionId() {
        return electionId;
    }

    public void setElectionId(String electionId) {
        this.electionId = electionId;
    }

    public void setName(String electionName) {
    }

    public void setCategory(String electionCategory) {
    }

    public void setDate(String electionDate) {
    }
}
