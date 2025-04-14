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

        // Check if contest and party exist
        if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
            // If no vote data exists, initialize an empty map
            Map<String, Integer> votesPerLevel = new HashMap<>();

            // Create a new Contest object with the given data
            Contest contest = new Contest(contestId, contestName, partyId);

            // Set the partyName for the contest
            contest.setPartyName(partyId);

            // Optionally set the candidateId if needed. For now, we'll pass an empty string.
            contest.setCandidateId(""); // You can replace this with the actual candidateId if required

            // Add the contest to the contestMap (avoiding duplicates)
            contestMap.putIfAbsent(contestId, contest);




            // Log the successful registration
        } else {
            // Log a warning if either party or contest is not found
        }
    }


    public void registerMunicipalityVotes(Map<String, String> electionData) {
        String electionDate = electionData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String contestId = electionData.get("ContestIdentifier");
        String partyId = electionData.get("AffiliationIdentifier");
        String candidateId = electionData.get("CandidateIdentifier");
        String votesStr = electionData.get("ValidVotes");

        try {
            int votes = Integer.parseInt(votesStr);

            if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
                Contest contest = contestMap.get(contestId);
                Affiliation party = partyMap.get(partyId);

                if (contest != null && party != null) {
                    Candidate candidate = candidateMap.get(candidateId);
                    if (candidate != null) {
                        party.addVotesForCandidate(candidateId, votes);
                        contest.addVotesForCandidateInAffiliation(partyId, candidateId, votes);
                    } else {
                        System.out.printf("Candidate with ID %s not found. Still adding party votes.%n", candidateId);
                        // Still register votes to the party level
                        party.addVotes("municipality", votes);
                    }

                    // Add the affiliation to the contest if not already present
                    if (!contest.getAffiliations().contains(party)) {
                        contest.addAffiliation(party);
                    }

                    System.out.printf("Registered vote: Contest=%s, Party=%s (%s), Candidate=%s, Votes=%d%n",
                            contest.getName(), party.getRegisteredName(), partyId, candidateId, votes);
                } else {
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
