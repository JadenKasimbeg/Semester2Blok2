package com.election.backendjava.Utils;

//import com.election.backendjava.Utils.Transformer;
import com.election.backendjava.Models.Constituency;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * A dummy {@link Transformer} that just prints the election data so you can get an understanding of what
 * information is available within each method.
 * <br>
 * <b>Please do NOT include this code in you project!</b>
 */
@Component
public class DutchElectionTransformer implements Transformer<Election> {
    private final Election election = new Election();
    private final Map<String, List<Constituency>> constituenciesMap = new HashMap<>();

    @Override
    public void registerElection(Map<String, String> electionData) {
        election.data = electionData;
//        System.out.printf("Found election information: %s\n", electionData);
    }

    @Override
    public void registerContest(Map<String, String> contestData) {
        election.data = contestData;
//        System.out.printf("Found contest information: %s\n", contestData);
    }

    @Override
    public void registerAffiliation(Map<String, String> affiliationData) {
        election.data = affiliationData;
//        System.out.printf("Found affiliation information: %s\n", affiliationData);
    }


    @Override
    public void registerCandidate(Map<String, String> candidateData) {
        election.data = candidateData;
//        System.out.printf("Found candidate information: %s\n", candidateData);
    }

    /**
     *
     * @param constituencyVoteData a {@code Map} containing information about the election, contest, affiliation and the
     *                            candidates/parties.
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

        if( candidateIdentifier == 0 ) {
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

            constituenciesMap
                    .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                    .stream()
                    .filter(c -> c.getAffiliationIdentifier() == affiliationIdentifier)
                    .findFirst()
                    .ifPresentOrElse(
                            existing -> existing.setValidPartyVotes(existing.getValidPartyVotes()),
                            () -> constituenciesMap.get(String.valueOf(contestIdentifier)).add(constituency)
                    );
        }

        if ( candidateIdentifier > 0  && validCandidateVotes > 0 ){
            Constituency candidateVote = new Constituency(
                    electionCategory,
                    registeredName,
                    contestName,
                    0,
                    electionName,
                    electionIdentifier,
                    0,
                    contestIdentifier,
                    validCandidateVotes,
                    electionDate,
                    candidateIdentifier
            );
            constituenciesMap
                    .computeIfAbsent(String.valueOf(contestIdentifier), k -> new ArrayList<>())
                    .add(candidateVote);
        }

        election.data = constituencyVoteData;

//        System.out.printf("Found consistency vote information: %s\n", constituencyVoteData);
    }

    @Override
    public void registerVotes(Map<String, String> votesData) {
        election.data = votesData;
//        System.out.printf("Found votes information: %s\n", votesData);
    }

    @Override
    public Election retrieve() {
        return election;
    }

    public List<Constituency> getConstituencyVotes() {
        List<Constituency> allConstituencies = new ArrayList<>();
        for (List<Constituency> constituencyList : constituenciesMap.values()) {
            allConstituencies.addAll(constituencyList);
        }
        return allConstituencies;
    }
}
