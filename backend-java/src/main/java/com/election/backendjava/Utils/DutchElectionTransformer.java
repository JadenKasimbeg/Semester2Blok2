package com.election.backendjava.Utils;

//import com.election.backendjava.Utils.Transformer;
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

        System.out.printf("Found election information: %s\n", electionData);
    }

    @Override
    public void registerContest(Map<String, String> contestData) {
        String contestId = contestData.get("CONTEST_IDENTIFIER");
        String name = contestData.get("CONTEST_NAME");

        // Only add contest if not already present
        contestMap.putIfAbsent(contestId, new Contest(contestId, name));
        election.addContest(contestMap.get(contestId));

        System.out.printf("Found contest information: %s\n", contestData);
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


        Affiliation party = new Affiliation(partyId, registeredName);
        partyMap.put(partyId, party);

//        System.out.printf("✅ Registered party: %s (%s)%n", registeredName, partyId);
    }

    @Override
    public void registerCandidate(Map<String, String> candidateData) {
//        System.out.printf("Found candidate information: %s\n", candidateData);
    }

    @Override
    public void registerVotes(Map<String, String> votesData) {
        String partyId = votesData.get("AffiliationIdentifier");
        String votesStr = votesData.get("ValidVotes");
        String municipality = votesData.get("MUNICIPALITY_NAME");
        String province = votesData.get("PROVINCE_NAME");

        int votes;
        try {
            votes = Integer.parseInt(votesStr);

        } catch (NumberFormatException e) {
//            System.out.println("Skipping vote registration: invalid number for party " + partyId + " → " + votesStr);
            return;
        }

        if (partyMap.containsKey(partyId)) {
            Affiliation party = partyMap.get(partyId);
            party.addVotes("national", votes);
            party.addVotes(province, votes);
            party.addVotes(municipality, votes);
        }

//        if (votes > 0) {
//            System.out.printf("✅ Registered votes for party %s: %d%n", partyId, votes);
//        }
    }


    @Override
    public Election retrieve() {
        return election;
    }

    public Map<String, Affiliation> getPartyMap() {
        return this.partyMap;
    }
}
