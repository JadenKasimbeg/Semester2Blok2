package com.election.backendjava.Utils;

//import com.election.backendjava.Utils.Transformer;

import com.election.backendjava.Models.*;
import com.election.backendjava.Models.Election;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
    private final Map<String, List<Constituency>> constituenciesMap = new HashMap<>();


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
        String candidateId = candidateData.get("CandidateIdentifier");
        String firstName = candidateData.get("FirstName");
        String lastName = candidateData.get("LastName");
        String affiliationId = candidateData.get("AffiliationIdentifier");

        Candidate candidate = new Candidate(candidateId, firstName, lastName, affiliationId);

        if (partyMap.containsKey(affiliationId)) {
            partyMap.get(affiliationId).addCandidate(candidate);
        }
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

        try {
            int votes = Integer.parseInt(votesStr);

            // Add to party total (e.g. "national" level)
            if (partyMap.containsKey(partyId)) {
                Affiliation party = partyMap.get(partyId);
                party.addVotes("national", votes);

                // Add to individual candidate
                for (Candidate candidate : party.getCandidates()) {
                    if (candidate.getId().equals(candidateId)) {
                        candidate.setVotes(candidate.getVotes() + votes);
                        break;
                    }
                }
            }

        } catch (NumberFormatException e) {
            System.err.printf("Error parsing votes: Invalid number format for votes (%s). Party ID: %s, Candidate ID: %s%n", votesStr, partyId, candidateId);

        }
    }

    /**
     * @param constituencyVoteData a {@code Map} containing information about the election, contest, affiliation and the
     *                             candidates/parties.
     */
    @Override
    public void registerConstituencyVotes(Map<String, String> constituencyVoteData) {

        String electionCategory = constituencyVoteData.get("ElectionCategory");
        String registeredName = constituencyVoteData.get("RegisteredName");
        String contestName = constituencyVoteData.get("ContestName");
        int validPartyVotes = Integer.parseInt(constituencyVoteData.get("ValidPartyVotes"));
        String electionName = constituencyVoteData.get("ElectionName");
        String electionIdentifier = constituencyVoteData.get("ElectionIdentifier");
        int affiliationIdentifier = Integer.parseInt(constituencyVoteData.get("AffiliationIdentifier"));
        int contestIdentifier = Integer.parseInt(constituencyVoteData.get("ContestIdentifier"));
        int validCandidateVotes = Integer.parseInt(constituencyVoteData.get("ValidCandidateVotes"));
        String electionDate = constituencyVoteData.get("ElectionDate");
        int candidateIdentifier = Integer.parseInt(constituencyVoteData.get("CandidateIdentifier"));

        if (candidateIdentifier == 0) {
            // Maak een Constituency object aan
            Constituency constituency = new Constituency(
                    electionCategory,
                    registeredName,
                    contestName,
                    validPartyVotes,
                    electionName,
                    electionIdentifier,
                    affiliationIdentifier,
                    contestIdentifier,
                    validCandidateVotes,
                    electionDate,
                    candidateIdentifier
            );

            boolean affiliationExists = constituenciesMap
                    .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                    .stream()
                    .anyMatch(c -> c.getAffiliationIdentifier() == affiliationIdentifier && c.getContestName().equals(contestName));

            if (!affiliationExists) {
                constituenciesMap
                        .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                        .add(constituency);
            }
        }

        if (candidateIdentifier > 0 && validCandidateVotes >= 0) {

            boolean candidateExists = constituenciesMap
                    .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                    .stream()
                    .anyMatch(c -> c.getCandidateIdentifier() == candidateIdentifier && c.getAffiliationIdentifier() == affiliationIdentifier);

            if (!candidateExists) {
                Constituency candidateVote = new Constituency(
                        electionCategory,
                        registeredName,
                        contestName,
                        0,
                        electionName,
                        electionIdentifier,
                        affiliationIdentifier,
                        contestIdentifier,
                        validCandidateVotes,
                        electionDate,
                        candidateIdentifier
                );
                constituenciesMap
                        .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                        .add(candidateVote);
            }

//        System.out.printf("Found consistency vote information: %s\n", constituencyVoteData);
        }
    }


    @Override
    public Election retrieve() {
        return election;
    }

    public Map<String, Affiliation> getPartyMap() {
        return this.partyMap;
    }

    public List<Constituency> getConstituencyVotes() {
        List<Constituency> allConstituencies = new ArrayList<>();
        for (List<Constituency> constituencyList : constituenciesMap.values()) {
            allConstituencies.addAll(constituencyList);
        }
        return allConstituencies;
    }

    public Map<String, Candidate> getCandidatesMap() {
        Map<String, Candidate> candidatesMap = new HashMap<>();
        for (Affiliation party : partyMap.values()) {
            for (Candidate candidate : party.getCandidates()) {
                String uniqueCandidateKey = candidate.getPartyId() + "_" + candidate.getId();
                System.out.println("✅ Adding candidate to map: " + uniqueCandidateKey + " → " + candidate.getFullName());

                candidatesMap.put(uniqueCandidateKey, candidate);
            }
        }
        return candidatesMap;
    }
}
