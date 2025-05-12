package com.election.backendjava.Utils;

//import com.election.backendjava.Utils.Transformer;
import com.election.backendjava.Models.Affiliation;
import com.election.backendjava.Models.Candidate;
import com.election.backendjava.Models.Contest;
import com.election.backendjava.Models.Election;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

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
    private final Set<String> residences = new HashSet<>();

    @Autowired
    private PostcodeToResidenceMapper postcodeMapper;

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
        String zipCode = votesData.get("ZipCode");

        String residence = null;
        if (zipCode != null && zipCode.length() >= 4) {
            String zipPrefix = zipCode.replaceAll("[^\\d]", "").substring(0, 4);
            residence = postcodeMapper.getResidence(zipPrefix);


            if (residence != null && !residence.isBlank()) {
                residence = residence.trim();
                residences.add(residence); // add to known residence set
            }
        }



        try {
            int votes = Integer.parseInt(votesStr);

            if (partyMap.containsKey(partyId)) {
                Affiliation party = partyMap.get(partyId);

                // National tally
                party.addVotes("national", votes);

                // Residence-specific tally
                if (residence != null && !residence.isBlank()) {
                    party.addVotes(residence, votes);
                }

                // Candidate votes
                for (Candidate candidate : party.getCandidates()) {
                    if (candidate.getId().equals(candidateId)) {
                        candidate.setVotes(candidate.getVotes() + votes);
                        break;
                    }
                }
            }

        } catch (NumberFormatException e) {
            System.err.println("❌ Could not parse votes: " + votesStr);
        }
    }





    @Override
    public Election retrieve() {
        return election;
    }

    public Map<String, Affiliation> getPartyMap() {
        return this.partyMap;
    }

    public Set<String> getResidences() {
        return this.residences;
    }
}
