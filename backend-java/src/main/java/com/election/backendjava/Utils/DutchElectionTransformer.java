package com.election.backendjava.Utils;

import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Contest;
import com.election.backendjava.Models.Election;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * A dummy {@link Transformer} that just prints the election data so you can get an understanding of what
 * information is available within each method.
 * <br>
 * <b>Please do NOT include this code in you project!</b>
 */
@Component
public class DutchElectionTransformer implements Transformer<Election> {

    private final Election election = new Election();
    private final Map<String, Contest> contestMap = new HashMap<>();
    private final Map<String, Affiliation> partyMap = new HashMap<>();
    private final Map<String, Candidate> candidateMap = new HashMap<>();


    @Override
    public void registerElection(Map<String, String> electionData) {
//        election.data = electionData;
        election.setElectionId(electionData.get("ELECTION_IDENTIFIER"));
        election.setName(electionData.get("ELECTION_NAME"));
        election.setCategory(electionData.get("ELECTION_CATEGORY"));
        election.setDate(electionData.get("ELECTION_DATE"));

//        System.out.printf("Found election information: %s\n", electionData);
    }

    @Override
    public void registerContest(Map<String, String> contestData) {
        String contestId = contestData.get("ContestIdentifier");
        String name = contestData.get("ContestName");
        String partyName = contestData.get("RegisteredName");

        // Only add contest if not already present
        contestMap.putIfAbsent(contestId, new Contest(contestId, name, partyName));
        election.addContest(contestMap.get(contestId));

//        System.out.printf("Found contest information: %s\n",name);
    }

    @Override
    public void registerAffiliation(Map<String, String> affiliationData) {
        System.out.println("hij gaat hier langs");
        String partyId = affiliationData.get("AffiliationIdentifier");
        String registeredName = affiliationData.get("RegisteredName");
        String contestId = affiliationData.get("ContestIdentifier");


        // Only add party if not already present
        partyMap.putIfAbsent(partyId, new Affiliation(partyId, registeredName));

        // Attach party to contest
        if (contestMap.containsKey(contestId)) {
            contestMap.get(contestId).addAffiliation(partyMap.get(partyId));
        }

//        System.out.printf("Registered party: %s (%s)%n", registeredName, partyId);
    }

    @Override
    public void registerCandidate(Map<String, String> candidateData) {
        System.out.println("hij gaat hier niet");
        String candidateId = candidateData.get("CandidateIdentifier");
        String firstName = candidateData.get("FirstName");
        String lastName = candidateData.get("LastName");
        String affiliationId = candidateData.get("AffiliationIdentifier");

        Candidate candidate = new Candidate(candidateId, firstName, lastName, affiliationId);

        if (partyMap.containsKey(affiliationId)) {
            partyMap.get(affiliationId).addCandidate(candidate);
        }

        candidateMap.put(candidateId, candidate);

    }

    @Override
    public void registerVotes(Map<String, String> votesData) {
        System.out.println(" hier oook nonnie");
        String electionDate = votesData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String votesStr = votesData.get("ValidVotes");
        String partyId = votesData.get("AffiliationIdentifier");
        String candidateId = votesData.get("CandidateIdentifier");
        String level = votesData.get("Level");  // Get the level (municipality, national, etc.)

        if (level == null || level.isEmpty()) {
            level = "national";  // Default to "national" if no level is specified
        }

        try {
            int votes = Integer.parseInt(votesStr);

            // Add to party total for the appropriate level
            if (partyMap.containsKey(partyId)) {
                Affiliation party = partyMap.get(partyId);
                party.addVotes(level, votes);  // Use dynamic level here

                // Add votes to the individual candidate
                for (Candidate candidate : party.getCandidates()) {
                    if (candidate.getId().equals(candidateId)) {
                        candidate.setVotes(candidate.getVotes() + votes);
                        break;
                    }
                }
            }

        } catch (NumberFormatException e) {
            // Handle number format exception
        }
    }

    public void registerMunicipality(Map<String, String> contestData) {
        String contestId = contestData.get("ContestIdentifier");
        String partyId = contestData.get("AffiliationIdentifier");
        String contestName = contestData.get("ContestName");
//        System.out.print("okeeeeeeeeeeeeee");

        if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
            Map<String, Integer> votesPerLevel = new HashMap<>();

            Contest contest = new Contest(contestId, contestName, partyId);

            contest.setPartyName(partyId);
            contest.setCandidateId("");
            contestMap.putIfAbsent(contestId, contest);
        }
    }

    public void registerMunicipalityVotes(Map<String, String> contestVoteData) {
        System.out.println("regista votes");

        String electionDate = contestVoteData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String contestId = contestVoteData.get("ContestIdentifier");
        String partyId = contestVoteData.get("AffiliationIdentifier");
        String candidateId = contestVoteData.get("CandidateIdentifier");
        String votesStr = contestVoteData.get("ValidVotes");

        try {
            int votes = Integer.parseInt(votesStr);

            if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
                Contest contest = contestMap.get(contestId);
                Affiliation party = partyMap.get(partyId);

                if (contest != null && party != null) {
                    Candidate candidate = candidateMap.get(candidateId);
                    party.addVotes("municipal", votes);
                    if (candidate != null) {
                        party.addVotesForCandidate(candidateId, votes);
                        contest.addVotesForCandidateInAffiliation(partyId, candidateId, votes);
                    }

                    else {
                        System.out.printf("Candidate with ID %s not found. Still adding party votes.%n", candidateId);
                    }

                    if (!contest.getAffiliations().contains(party)) {
                        contest.addAffiliation(party);
                    }

                    System.out.printf("Registered vote: Contest=%s, Party=%s (%s), Candidate=%s, Votes=%d%n",
                            contest.getContestName(), party.getRegisteredName(), partyId, candidateId, votes);
                }

                else {
                    System.out.printf("Contest or Party not found for contestId=%s or partyId=%s%n", contestId, partyId);
                }
            } else {
                System.out.printf("Invalid contest or party ID: contestId=%s, partyId=%s%n", contestId, partyId);
            }

        } catch (NumberFormatException e) {
            System.out.printf("Invalid vote count: '%s' for contestId=%s and partyId=%s%n", votesStr, contestId, partyId);
        }
    }

    @Override
    public Election retrieve() {
        return election;
    }

    public Map<String, Affiliation> getPartyMap() {
        return this.partyMap;
    }

    public Map<String, Contest> getContestMap() {
        return this.contestMap;
    }

}
