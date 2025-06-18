package com.election.backendjava.Utils;

import com.election.backendjava.DTO.CheckCandidateDTO;
import com.election.backendjava.DTO.CheckPartyDTO;
import com.election.backendjava.Entities.AffiliationEntity;
import com.election.backendjava.Entities.CandidateEntity;
import com.election.backendjava.Models.*;
import com.election.backendjava.Models.Election;
import com.election.backendjava.Models.*;
import com.election.backendjava.Repositories.AffiliationRepository;
import com.election.backendjava.Repositories.CandidateRepository;
import com.election.backendjava.Services.ConstituencyService;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.logging.Logger;

import static org.springframework.boot.Banner.Mode.LOG;

/**
 * A dummy {@link Transformer} that just prints the election data so you can get an understanding of what
 * information is available within each method.
 * <br>
 * <b>Please do NOT include this code in your project!</b>
 */
@Component
public class DutchElectionTransformer implements Transformer<Election> {
    private final Election election = new Election();
    private final List<ReportingStation> reportingStationData = new ArrayList<>();
    private final Map<String, Contest> contestMap = new HashMap<>();
    private final Map<String, Affiliation> partyMap = new HashMap<>();
    private final Map<String, Candidate> candidateMap = new HashMap<>();
    private final Map<String, List<Constituency>> constituenciesMap = new HashMap<>();
    private final Map<String, List<Contest>> municipalityMap = new HashMap<>();
    private final Set<String> residences = new HashSet<>();
    private static final Logger LOG = Logger.getLogger(DutchElectionProcessor.class.getName());

    @Autowired
    private ConstituencyService constituencyService;

    @Autowired
    private PostcodeToResidenceMapper postcodeMapper;

    @Autowired
    private AffiliationRepository affiliationRepository;

    @Autowired
    private CandidateRepository candidateRepository;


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
        String partyName = contestData.get("RegisteredName");

        // Only add contest if not already present
        contestMap.putIfAbsent(contestId, new Contest(contestId, name, partyName));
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

        if (!affiliationRepository.existsById(partyId)) {
            AffiliationEntity entity = new AffiliationEntity(partyId, registeredName);
            affiliationRepository.save(entity);
        }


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
    public void registerUnitVotes(Map<String, String> unitVotesData) {
        String rId = unitVotesData.get("ReportingUnitIdentifier");
        String rPartyId = unitVotesData.get("AffiliationIdentifier");
        String rName = unitVotesData.get("ReportingStationName");
        String rZipcode = unitVotesData.get("ZipCode");
        String rElectionId = unitVotesData.get("ElectionIdentifier");
        String rParty = partyMap.containsKey(rPartyId)
                ? partyMap.get(rPartyId).getRegisteredName()
                : null;

        int rVotes = Integer.parseInt(unitVotesData.get("ValidVotes"));
        String rAuthorityName = unitVotesData.get("AuthorityName");

        if (rPartyId != null && rZipcode != null) {
            ReportingStation rList = new ReportingStation(
                    rId, rPartyId, rName, rZipcode, rParty, rVotes, rAuthorityName, rElectionId
            );
            reportingStationData.add(rList);
            LOG.fine("Registered reporting station: name=%s, zipcode=%s, party=%s, votes=%d"
                    .formatted(rName, rZipcode, rParty, rVotes));
        } else {
            LOG.warning("Missing party ID or zipcode for reporting station: name=%s, partyId=%s"
                    .formatted(rName, rPartyId));
        }
    }


    public ArrayList<ReportingStation> getReportingStations() {
        return new ArrayList<>(reportingStationData);
    }


    @Override
    public void registerVotes(Map<String, String> votesData) {
        String electionDate = votesData.get("ElectionDate");
        if (electionDate == null || !electionDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return;
        }

        String year = electionDate.substring(0, 4); // "2021", "2023"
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
                residences.add(residence);
            }
        }

        try {
            int votes = Integer.parseInt(votesStr);

            // Add to party total (e.g. "national" level)
            if (partyMap.containsKey(partyId)) {
                Affiliation party = partyMap.get(partyId);
                party.addVotes("national", votes); // ✅ for national total
                party.addVotesForYear(Integer.parseInt(year), votes); // ✅ for chart

                // Add to individual candidate
                // ✅ Track per residence if available
                if (residence != null && !residence.isBlank()) {
                    party.addVotes(residence, votes);
                }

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

    public void registerMunicipalityVotes(Map<String, String> contestVoteData) {
        String electionDate = contestVoteData.get("ElectionDate");
        if (electionDate == null || !electionDate.startsWith("2023")) {
            return;
        }

        String contestId = contestVoteData.get("ContestIdentifier");
        String partyId = contestVoteData.get("AffiliationIdentifier");
        String candidateId = contestVoteData.get("CandidateIdentifier");
        String municipalityName = contestVoteData.get("MunicipalityName");
        String canidateVotes = contestVoteData.get("ValidCandidateVotes");

        if (municipalityName == null || municipalityName.isEmpty()) {
            municipalityName = "Unknown";
        }

        try {
            int votes = Integer.parseInt(canidateVotes);

            if (partyMap.containsKey(partyId) && contestMap.containsKey(contestId)) {
                Contest contest = contestMap.get(contestId);
                Affiliation party = partyMap.get(partyId);

                if (contest != null && party != null) {
                    contest.setPartyName(party.getRegisteredName());
                    contest.setMunicipalityName(municipalityName);

                    municipalityMap
                            .computeIfAbsent(municipalityName, k -> new ArrayList<>())
                            .add(contest);

                    // Add votes per municipality (for party)
                    party.addVotes(municipalityName, votes);

                    if (candidateId == null || candidateId.isEmpty()) {
                        party.addVotes("municipal", votes);
                    } else {
                        party.addVotes("municipal", votes);
                        contest.addVotesForCandidateInAffiliation(partyId, candidateId, votes);
                    }

                    // Ensure this party is registered in the contest's affiliations
                    if (!contest.getAffiliations().contains(party)) {
                        contest.addAffiliation(party);
                    }

                }

            }
        } catch (NumberFormatException e) {
        }
    }

    @Override
    public void registerConstituencyVotes(Map<String, String> constituencyVoteData) {
        String electionCategory = constituencyVoteData.get("ElectionCategory");
        String registeredName = constituencyVoteData.get("RegisteredName");
        String contestName = constituencyVoteData.get("ContestName");
        int validPartyVotes = Integer.parseInt(constituencyVoteData.get("ValidPartyVotes"));
        String electionName = constituencyVoteData.get("ElectionName");
        String electionIdentifier = constituencyVoteData.get("ElectionIdentifier");
        String affiliationIdentifier = constituencyVoteData.get("AffiliationIdentifier");
        int contestIdentifier = Integer.parseInt(constituencyVoteData.get("ContestIdentifier"));
        int validCandidateVotes = Integer.parseInt(constituencyVoteData.get("ValidCandidateVotes"));
        String electionDate = constituencyVoteData.get("ElectionDate");
        int candidateIdentifier = Integer.parseInt(constituencyVoteData.get("CandidateIdentifier"));

        String compositeKey = electionIdentifier + "::" + contestIdentifier;

        // Haal AffiliationEntity op via repository
        AffiliationEntity affiliationEntity = affiliationRepository.findById(affiliationIdentifier).orElse(null);

        if (affiliationEntity == null) {
            System.err.println("AffiliationEntity niet gevonden voor id: " + affiliationIdentifier);
            return;  // of gooi een exception als dat beter is
        }

        if (candidateIdentifier == 0) {
            Constituency constituency = new Constituency(
                    electionCategory,
                    registeredName,
                    contestName,
                    validPartyVotes,
                    electionName,
                    electionIdentifier,
                    affiliationEntity,
                    contestIdentifier,
                    validCandidateVotes,
                    electionDate,
                    candidateIdentifier);

            // Opslaan in DB
            constituencyService.save(constituency);

            // Lokale map updaten (optioneel)
            CheckPartyDTO checkParty = new CheckPartyDTO(constituenciesMap, compositeKey);
            checkParty.addPartyConstituencyIfNotExists(contestIdentifier, constituency);
        }

        if (candidateIdentifier > 0 && validCandidateVotes >= 0) {
            Constituency candidateVote = new Constituency(
                    electionCategory,
                    registeredName,
                    contestName,
                    0,
                    electionName,
                    electionIdentifier,
                    affiliationEntity,
                    contestIdentifier,
                    validCandidateVotes,
                    electionDate,
                    candidateIdentifier);

            // Opslaan in DB
            constituencyService.save(candidateVote);

            // Lokale map updaten (optioneel)
            CheckCandidateDTO checkCandidateDTO = new CheckCandidateDTO(constituenciesMap, compositeKey);
            checkCandidateDTO.addCandidateConstituencyIfNotExists(contestIdentifier, candidateVote);
        }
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
                candidatesMap.put(uniqueCandidateKey, candidate);
            }
        }
        return candidatesMap;
    }

    public void persistElectionData() {
        // Cache om dubbele CandidateEntity instanties met hetzelfde ID te voorkomen
        Map<String, CandidateEntity> candidateEntityCache = new HashMap<>();

        for (Affiliation party : partyMap.values()) {
            // Bouw JPA entity voor Affiliation
            AffiliationEntity affiliationEntity = new AffiliationEntity(party.getId(), party.getRegisteredName());
            affiliationEntity.setVotesPerLevel(party.getVotesPerLevel());
            affiliationEntity.setVotesPerYear(party.getVotesPerYear());

            List<CandidateEntity> candidateEntities = new ArrayList<>();

            for (Candidate candidate : party.getCandidates()) {
                // Gebruik cache om meerdere instanties met hetzelfde ID te voorkomen
                CandidateEntity candidateEntity = candidateEntityCache.computeIfAbsent(candidate.getId(), id -> {
                    CandidateEntity newEntity = new CandidateEntity();
                    newEntity.setId(candidate.getId()); // Alleen nodig als je ID's zelf beheert
                    newEntity.setFirstName(candidate.getFirstName());
                    newEntity.setLastName(candidate.getLastName());
                    newEntity.setVotes(candidate.getVotes());
                    return newEntity;
                });

                // Koppel de kandidaat aan de juiste Affiliation
                candidateEntity.setAffiliation(affiliationEntity);
                candidateEntities.add(candidateEntity);
            }

            affiliationEntity.setCandidates(candidateEntities);
            affiliationRepository.save(affiliationEntity);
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

    public Set<String> getResidences() {
        return this.residences;
    }
}
