package com.election.backendjava.Utils;

import com.election.backendjava.Models.Affiliation;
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
        String contestId = contestData.get("CONTEST_IDENTIFIER");
        String name = contestData.get("CONTEST_NAME");

        // Only add contest if not already present
        contestMap.putIfAbsent(contestId, new Contest(contestId, name));
        election.addContest(contestMap.get(contestId));

//        System.out.printf("Found contest information: %s\n", contestData);
    }

    @Override
    public void registerAffiliation(Map<String, String> affiliationData) {
        String partyId = affiliationData.get("AffiliationIdentifier");
        String registeredName = affiliationData.get("RegisteredName");
        String contestId = affiliationData.get("CONTEST_IDENTIFIER");

        // Only add party if not already present
        partyMap.putIfAbsent(partyId, new Affiliation(partyId, registeredName));

        // Attach party to contest
        if (contestMap.containsKey(contestId)) {
            contestMap.get(contestId).addAffiliation(partyMap.get(partyId));
        }

//        System.out.printf("✅ Registered party: %s (%s)%n", registeredName, partyId);
    }

    @Override
    public void registerCandidate(Map<String, String> candidateData) {
//        System.out.printf("Found candidate information: %s\n", candidateData);
    }

    @Override
    public void registerVotes(Map<String, String> votesData) {
        String electionDate = votesData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String votesStr = votesData.get("ValidVotes");
        String partyId = votesData.get("AffiliationIdentifier");

        try {
            int votes = Integer.parseInt(votesStr);

            if (partyMap.containsKey(partyId)) {
                Affiliation party = partyMap.get(partyId);
                party.addVotes("national", votes);
            }

        } catch (NumberFormatException e) {
//            System.out.printf("Could not parse votes: '%s'%n", votesStr);
        }
    }

    public void registerMunicipalityVotes(Map<String, String> votesData) {
        String electionDate = votesData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String contestId = votesData.get("CONTEST_IDENTIFIER");
        String partyId = votesData.get("AffiliationIdentifier");
        String candidateId = votesData.get("CandidateIdentifier");
        String votesStr = votesData.get("ValidVotes");

        try {
            // Parse the number of valid votes
            int votes = Integer.parseInt(votesStr);

            // Check if the contest and party exist
            if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
                // Retrieve the contest and affiliation objects
                Contest contest = contestMap.get(contestId);
                Affiliation party = partyMap.get(partyId);

                // If party and contest exist, register the vote
                if (contest != null && party != null) {

                    party.addVotesForCandidate(candidateId, votes);
                    contest.addVotesForParty(partyId, votes);

                }

            }

        } catch (NumberFormatException e) {
            // Log the error if votes are not a valid integer

        }
    }


    public void registerMunicipality(Map<String, String> contestData) {
        String contestId = contestData.get("CONTEST_IDENTIFIER");
        String partyId = contestData.get("AffiliationIdentifier");
        String contestName = contestData.get("ContestName");

        // Check if contest and party exist
        if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
            // If no vote data exists, initialize an empty map
            Map<String, Integer> votesPerLevel = new HashMap<>();

            // Create a new Contest object with the given data
            Contest contest = new Contest(contestId, contestName);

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
