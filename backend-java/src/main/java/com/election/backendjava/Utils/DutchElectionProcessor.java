package com.election.backendjava.Utils;

import com.election.backendjava.Models.Contest;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLOutput;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Processes the XML data files for the Dutch elections. It is completely model agnostic. This means that it
 * doesn't have any knowledge of the data model that is being used by the application. All the datamodel specific
 * logic must be provided by a separate class that implements the {@link Transformer} interface.<br>
 * At its current state it processes the files in a two-step process. First it constructs the 'kieskringen' and
 * the 'kieslijsten', secondly it processes the vote counts. It behaves similar as the
 * <a href="https://www.baeldung.com/java-visitor-pattern">visitor pattern</a>.<br>
 * The full dataset consists of three types of files.
 * <ol>
 *     <li>one file per 'kieskring' containing the 'kieslijsten'</li>
 *     <li>one file per 'kieskring' containing the total votes within that 'kieskring' per candidate</li>
 *     <li>one file per municipality containing per reporting unit, the votes per candidate</li>
 * </ol>
 * <em>When processing the files only the first and third type of files are processed by this implementation at this
 * moment, but can be changed if needed!</em><br>
 * <br>
 * The data in the XML files has a more or less hierarchy structure. When a method of the transformer is called, a
 * {@link Map} containing all the information on that level, including the information at the higher levels,
 * is provided. The {@link Map} is specified as: Map&lt;String, String>. It is up to the transformer to convert any
 * numerical information from its {@link String} representation into its appropriate datatype.<br>
 * <br>
 * <em>It assumes that filenames have NOT been changed and that the content has not been altered!
 * The code assumes that there is no whitespace between the open and closing tags.</em><br>
 * <br>
 * Here is an example on how this class could be used.
 * <pre>
 *     DutchElectionTransformer creator = new DutchElectionTransformer();
 *     DutchElectionProcessor<Election> electionProcessor = new DutchElectionProcessor<>(creator);
 *     Election election = electionProcessor.processResults("TK2023", PathUtils.getResourcePath("/EML_bestanden_TK2023_HvA_UvA"));
 * </pre>
 * <br>
 * <em>You are encouraged to alter this class so it suits your needs! :-)</em>
 */
public class DutchElectionProcessor<E> {
    private static final Logger LOG = Logger.getLogger(DutchElectionProcessor.class.getName());
    private final Transformer<E> transformer;

    // Common attribute name that is use on multiple tags.
    public static final String ID = "Id";

    /*
     The tag names on the election level within the XML files which are also used as keys in the maps when calling
     the methods of the transformer.
     */

    public static final String MANAGING_AUTHORITY = "ManagingAuthority";
    public static final String AUTHORITY_IDENTIFIER = "AuthorityIdentifier";
    public static final String AUTHORITY_NAME = "AuthorityName";
    public static final String ELECTION = "Election";
    public static final String ELECTION_IDENTIFIER = "ElectionIdentifier";
    public static final String ELECTION_NAME = "ElectionName";
    public static final String ELECTION_CATEGORY = "ElectionCategory";
    public static final String ELECTION_DATE = "ElectionDate";

    /*
     The tag names on the contest level within the XML files which are also used as keys in the maps when calling
     the methods of the transformer.
     */

    public static final String CONTEST = "Contest";
    public static final String CONTEST_IDENTIFIER = "ContestIdentifier";
    public static final String CONTEST_NAME = "ContestName";

    /*
     The tag names on the affiliation level within the XML files which are also used as keys in the maps when calling
     the methods of the transformer.
     */
    public static final String AFFILIATION = "Affiliation";
    public static final String AFFILIATION_IDENTIFIER = "AffiliationIdentifier";
    public static final String REGISTERED_NAME = "RegisteredName";

    /*
     The tag names on the candidate level within the XML files which are also used as keys in the maps when calling
     the methods of the transformer.
     */
    public static final String CANDIDATE = "Candidate";
    public static final String CANDIDATE_IDENTIFIER = "CandidateIdentifier";
    public static final String PERSON_NAME = "PersonName";
    public static final String NAME_LINE = "NameLine";
    public static final String INITIALS = "Initials"; // For convenience, is used as a key in the data-maps.
    public static final String FIRST_NAME = "FirstName";
    public static final String LAST_NAME_PREFIX = "NamePrefix";
    public static final String LAST_NAME = "LastName";

    /*
     The tag names on the reporting unit level within the XML files which are also used as keys in the maps when calling
     the methods of the transformer.
     */
    public static final String REPORTING_UNIT_IDENTIFIER = "ReportingUnitIdentifier";
    public static final String REPORTING_UNIT_NAME = "ReportingStationName";
    public static final String SELECTION = "Selection";
    public static final String REPORTING_UNIT_VOTES = "ReportingUnitVotes";
    public static final String VALID_VOTES = "ValidVotes";
    public static final String TOTAL_VOTES = "TotalVotes";
    public static final String VALID_PARTY_VOTES = "ValidPartyVotes";
    public static final String VALID_CANDIDATE_VOTES = "ValidCandidateVotes";
    public static final String VALID_CONTEST_VOTES = "ValidContestVotes";
    public static final String ZIPCODE = "ZipCode"; // For convenience, is used as a key in the data-maps.

    // Used internally
    private static final String NAME_TYPE = "NameType";
    private static final String INVALID_NAME = "INVALID";
    private static final String NO_ZIPCODE = "";

    /**
     * Creates a new instance that will use the provided transformer for transforming the data into the
     * application specific models.
     *
     * @param transformer the {@link Transformer} that will take care of transforming the data into the application
     *                    specific models.
     */
    public DutchElectionProcessor(Transformer<E> transformer) {
        this.transformer = transformer;
    }

    /**
     * Traverses all the folders within the specified folder and calls the appropriate methods of the transformer.
     * While processing the files it will skip any file that has a different election-id than the one specified.
     * Currently, it only processes the files containing the 'kieslijsten' and the votes per reporting unit.
     * <pre>
     * NOTE: It assumes that there are <b>NO</b> whitespace characters between the tags other than within text values!
     * </pre>
     *
     * @param electionId the identifier for the of the files that should be processed, for example <i>TK2023</i>.
     * @param folderName The name of the folder that contains the files containing the election data.
     * @return returns the result as defined by the {@link Transformer#retrieve()} method.
     * @throws IOException        in case something goes wrong while reading the file.
     * @throws XMLStreamException when a file has not the expected format. One example is a file that has been formatted
     *                            for better readability.
     */
    public E processResults(String electionId, String folderName) throws IOException, XMLStreamException {
        LOG.info("Loading election data from %s".formatted(folderName));

        Map<String, String> electionData = new HashMap<>();
        electionData.put(ELECTION_IDENTIFIER, electionId);

        List<Path> files = PathUtils.findFilesToScan(folderName, "Kandidatenlijsten_%s_".formatted(electionId));
        for (Path electionFile : files) {
            LOG.fine("Found: %s".formatted(electionFile));
            XMLParser parser = new XMLParser(new FileInputStream(electionFile.toString()));
            processElection(electionData, parser);
            processContest(electionData, parser);
        }

        for (Path votesPerConstituencyFile : PathUtils.findFilesToScan(folderName, "Telling_%s_kieskring".formatted(electionId))) {
            LOG.fine("Found: %s".formatted(votesPerConstituencyFile));
            XMLParser parser = new XMLParser(new FileInputStream(votesPerConstituencyFile.toString()));
            processElection(electionData, parser);
            processConstituencyVotes(electionData, parser);
        }

        for (Path votesPerReportingStationFile : PathUtils.findFilesToScan(folderName, "Telling_%s_gemeente".formatted(electionId))) {
            LOG.fine("Found: %s".formatted(votesPerReportingStationFile));
            XMLParser parser = new XMLParser(new FileInputStream(votesPerReportingStationFile.toString()));
            XMLParser parsertwo = new XMLParser(new FileInputStream(votesPerReportingStationFile.toString()));
            processElection(electionData, parser);
            processVotes(electionData, parser);
            processContest(electionData, parser);
            processMunicipalityAndVotes(electionData, parsertwo);

        }

        return transformer.retrieve();
    }

    private void processMunicipalityAndVotes(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        Map<String, Integer> totalVotesByParty = new HashMap<>();

        if (parser.findBeginTag(MANAGING_AUTHORITY)) {

            // Parse municipality info
            if (parser.findBeginTag(AUTHORITY_IDENTIFIER)) {
                String municipalityId = parser.getAttributeValue(null, "Id");
                String municipalityName = parser.getElementText().trim();

                electionData.put("MunicipalityId", municipalityId);
                electionData.put("MunicipalityName", municipalityName);

                parser.findAndAcceptEndTag(AUTHORITY_IDENTIFIER);
            } else {
                LOG.warning("Missing <AuthorityIdentifier> inside <ManagingAuthority>");
            }

            parser.findAndAcceptEndTag(MANAGING_AUTHORITY);
        } else {
            LOG.warning("Missing <ManagingAuthority> tag.");
            return;
        }

        // Handle votes
        if (parser.findBeginTag(CONTEST)) {

            int contestId = 0;
            String contestName = null;

            if (parser.findBeginTag(CONTEST_IDENTIFIER)) {
                contestId = parser.getIntegerAttributeValue(null, "Id", 0);
                if (parser.findBeginTag(CONTEST_NAME)) {
                    contestName = parser.getElementText().trim();
                    parser.findAndAcceptEndTag(CONTEST_NAME);
                }
                parser.findAndAcceptEndTag(CONTEST_IDENTIFIER);
            }

            if (parser.findBeginTag(TOTAL_VOTES)) {
                int currentAffiliationIdentifier = 0;

                while (parser.findBeginTag(SELECTION)) {

                    int candidateId = 0;

                    Map<String, String> municiData = new HashMap<>(electionData);
                    municiData.put(CONTEST_IDENTIFIER, String.valueOf(contestId));
                    municiData.put(CONTEST_NAME, contestName);

                    // Move inside <Selection> to find child start tag
                    if (parser.nextTag() == XMLStreamConstants.START_ELEMENT) {
                        String childTag = parser.getLocalName();

                        switch (childTag) {
                            case AFFILIATION_IDENTIFIER:
                                currentAffiliationIdentifier = parser.getIntegerAttributeValue(null, ID, 0);

                                String partyId = parser.getAttributeValue(null, "Id");
                                municiData.put(AFFILIATION_IDENTIFIER, partyId);

                                if (parser.findBeginTag(REGISTERED_NAME)) {
                                    municiData.put(REGISTERED_NAME, parser.getElementText().trim());
                                    parser.findAndAcceptEndTag(REGISTERED_NAME);
                                }

                                if (parser.findBeginTag(VALID_VOTES)) {
                                    String votesText = parser.getElementText().trim();
                                    municiData.put(VALID_PARTY_VOTES, votesText);
                                    parser.findAndAcceptEndTag(VALID_VOTES);

                                    // Update total votes per party
                                    int votes = 0;
                                    try {
                                        votes = Integer.parseInt(votesText);
                                    } catch (NumberFormatException e) {
                                        LOG.warning("Invalid number format for votes: " + votesText);
                                    }
                                    String partyName = municiData.get(REGISTERED_NAME);
                                    if (partyName != null) {
                                        totalVotesByParty.put(partyName, totalVotesByParty.getOrDefault(partyName, 0) + votes);
                                    }
                                }

                                parser.findAndAcceptEndTag(AFFILIATION_IDENTIFIER);
                                break;

                            case CANDIDATE:
                                municiData.put(AFFILIATION_IDENTIFIER, String.valueOf(currentAffiliationIdentifier));

                                if (parser.findBeginTag(CANDIDATE_IDENTIFIER)) {

                                    municiData.put(CANDIDATE_IDENTIFIER, parser.getAttributeValue(null, ID));

                                    parser.findAndAcceptEndTag(CANDIDATE_IDENTIFIER);
                                }

                                if (parser.findBeginTag(VALID_VOTES)) {
                                    String votesText = parser.getElementText().trim();
                                    municiData.put(VALID_CANDIDATE_VOTES, votesText);
                                    parser.findAndAcceptEndTag(VALID_VOTES);
                                }

                                parser.findAndAcceptEndTag(CANDIDATE);
                                break;

                            default:
                                LOG.warning("Unexpected tag inside <Selection>: " + childTag);
                                break;
                        }
                    } else {
                        LOG.warning("Expected start tag inside <Selection>, found something else.");
                    }
                    transformer.registerMunicipalityVotes(municiData);
                    parser.findAndAcceptEndTag(SELECTION);
                }

                parser.findAndAcceptEndTag(TOTAL_VOTES);
            }

            parser.findAndAcceptEndTag(CONTEST);
        } else {
            LOG.warning("Missing <Contest> inside municipality vote section.");
        }
    }

    private void processElection(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        if (parser.findBeginTag(MANAGING_AUTHORITY)) {
            String authorityIdentifier = null;
            if (parser.findBeginTag(AUTHORITY_IDENTIFIER)) {
                authorityIdentifier = parser.getAttributeValue(null, ID);
                String authorityName = parser.getElementText();
                electionData.put(AUTHORITY_IDENTIFIER, authorityIdentifier);
                electionData.put(AUTHORITY_NAME, authorityName);

//                if (!"CSB".equals(authorityIdentifier)) {
//                    System.out.println("Parsed AuthorityIdentifier: " + authorityIdentifier + " - " + authorityName);
//                }

                parser.findAndAcceptEndTag(AUTHORITY_IDENTIFIER);
            }
            parser.findAndAcceptEndTag(MANAGING_AUTHORITY);
        }

        if (parser.findBeginTag(ELECTION_IDENTIFIER)) {
            String expectedElectionId = electionData.get(ELECTION_IDENTIFIER);

            String electionId = parser.getAttributeValue(null, ID);
            electionData.put(ELECTION_IDENTIFIER, electionId);
            if (electionData.containsKey(ELECTION_IDENTIFIER) && expectedElectionId.equals(electionId)) {
                if (parser.findBeginTag(ELECTION_NAME)) {
                    String electionName = parser.getElementText();
                    parser.findAndAcceptEndTag(ELECTION_NAME);

                    electionData.put(ELECTION_NAME, electionName);
                }
                if (parser.findBeginTag(ELECTION_CATEGORY)) {
                    String electionCategory = parser.getElementText();
                    parser.findAndAcceptEndTag(ELECTION_CATEGORY);

                    electionData.put(ELECTION_CATEGORY, electionCategory);
                }
                if (parser.findBeginTag(ELECTION_DATE)) {
                    String electionDate = parser.getElementText();
                    parser.findAndAcceptEndTag(ELECTION_DATE);

                    electionData.put(ELECTION_DATE, electionDate);
                }

                transformer.registerElection(electionData);

                parser.findAndAcceptEndTag(ELECTION_IDENTIFIER);
            } else {
                LOG.warning("The %s %s does not match the expected identifier %s".formatted(ELECTION_IDENTIFIER, electionId, expectedElectionId));
                parser.findAndAcceptEndTag(ELECTION);
            }
        }
    }


    private void processContest(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        if (parser.findBeginTag(CONTEST)) {
            int id = 0;
            String name = null;
            if (parser.findBeginTag(CONTEST_IDENTIFIER)) {
                id = parser.getIntegerAttributeValue(null, ID, 0);
                if (parser.findBeginTag(CONTEST_NAME)) {
                    name = parser.getElementText();
                    parser.findAndAcceptEndTag(CONTEST_NAME);
                }
                parser.findAndAcceptEndTag(CONTEST_IDENTIFIER);
            }

            Map<String, String> contestData = new HashMap<>(electionData);
            contestData.put(CONTEST_IDENTIFIER, String.valueOf(id));
            contestData.put(CONTEST_NAME, name);

            transformer.registerContest(contestData);

            parser.findBeginTag(AFFILIATION);
            while (parser.getLocalName().equals(AFFILIATION)) {
                processAffiliation(contestData, parser);
            }

            if (!parser.findAndAcceptEndTag(CONTEST)) {
                LOG.warning("Can't find %s closing tag.".formatted(CONTEST));
            }
        } else {
            LOG.warning("Can't find %s opening tag.".formatted(CONTEST));
        }
    }


    private void processAffiliation(Map<String, String> contestData, XMLParser parser) throws XMLStreamException {
        if (parser.findBeginTag(AFFILIATION)) {
            int id = 0;
            String name = INVALID_NAME;
            if (parser.findBeginTag(AFFILIATION_IDENTIFIER)) {
                id = parser.getIntegerAttributeValue(null, ID, 0);
                if (parser.findBeginTag(REGISTERED_NAME)) {
                    name = parser.getElementText();
                }
                parser.findAndAcceptEndTag(REGISTERED_NAME);
                parser.findAndAcceptEndTag(AFFILIATION_IDENTIFIER);
            }

            Map<String, String> affiliationData = new HashMap<>(contestData);
            affiliationData.put(AFFILIATION_IDENTIFIER, String.valueOf(id));
            affiliationData.put(REGISTERED_NAME, name);

            transformer.registerAffiliation(affiliationData);

            parser.findBeginTag(CANDIDATE);
            while (parser.getLocalName().equals(CANDIDATE)) {
                processCandidate(affiliationData, parser);
            }

            parser.findAndAcceptEndTag(AFFILIATION);
        }
    }


    private void processCandidate(Map<String, String> affiliationData, XMLParser parser) throws XMLStreamException {
        int id = 0;
        String initials = null;
        String firstName = null;
        String lastNamePrefix = null;
        String lastName = null;

        parser.nextBeginTag(CANDIDATE);
        if (parser.findBeginTag(CANDIDATE_IDENTIFIER)) {
            id = parser.getIntegerAttributeValue(null, ID, 0);
        }
        if (parser.findBeginTag(PERSON_NAME)) {
            if (parser.findBeginTag(NAME_LINE) && INITIALS.equals(parser.getAttributeValue("", NAME_TYPE))) {
                initials = parser.getElementText().trim();
                parser.findAndAcceptEndTag(NAME_LINE);
            }
            if (parser.getLocalName().equals(FIRST_NAME)) {
                firstName = parser.getElementText().trim();
                parser.findAndAcceptEndTag(FIRST_NAME);
            }
            if (parser.getLocalName().equals(LAST_NAME_PREFIX)) {
                if (parser.findBeginTag(LAST_NAME_PREFIX)) {
                    lastNamePrefix = parser.getElementText().trim();
                    parser.findAndAcceptEndTag(LAST_NAME_PREFIX);
                }
            }
            if (parser.findBeginTag(LAST_NAME)) {
                lastName = parser.getElementText().trim();
                parser.findAndAcceptEndTag(LAST_NAME);
            }
            parser.findAndAcceptEndTag(PERSON_NAME);
        }
        parser.findAndAcceptEndTag(CANDIDATE);

        Map<String, String> candidateData = new HashMap<>(affiliationData);
        candidateData.put(CANDIDATE_IDENTIFIER, String.valueOf(id));
        if (initials != null) {
            candidateData.put(INITIALS, (initials));
        }
        if (firstName != null) {
            candidateData.put(FIRST_NAME, firstName);
        }
        if (lastName != null) {
            candidateData.put(LAST_NAME_PREFIX, lastNamePrefix);
        }
        if (lastName != null) {
            candidateData.put(LAST_NAME, lastName);
        }

        transformer.registerCandidate(candidateData);
    }

    private void processVotes(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        if (parser.findBeginTag(CONTEST)) {

            int contestId = 0;
            if (parser.findBeginTag(CONTEST_IDENTIFIER)) {
                contestId = parser.getIntegerAttributeValue(null, ID, 0);
                parser.findAndAcceptEndTag(CONTEST_IDENTIFIER);
            }

            Map<String, String> contestData = new HashMap<>(electionData);
            contestData.put(CONTEST_IDENTIFIER, String.valueOf(contestId));

            if (parser.findBeginTag("ReportingUnitVotes")) {
                while (parser.findBeginTag(REPORTING_UNIT_VOTES)) {
                    processReportingUnit(electionData, parser);
                    parser.findAndAcceptEndTag(REPORTING_UNIT_VOTES);
                }
                parser.findAndAcceptEndTag("ReportingUnitVotes");
            }

            parser.findAndAcceptEndTag(CONTEST);
        }
    }


    private void processConstituencyVotes(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        Map<String, String> constituencyVotesData = new HashMap<>(electionData);

        if (parser.findBeginTag(CONTEST)) {
            int contestId = 0;
            String contestName = null;


            if (parser.findBeginTag(CONTEST_IDENTIFIER)) {
                contestId = parser.getIntegerAttributeValue(null, ID, 0);

                if (parser.findBeginTag(CONTEST_NAME)) {
                    contestName = parser.getElementText().trim();
                    parser.findAndAcceptEndTag(CONTEST_NAME);
                }
                parser.findAndAcceptEndTag(CONTEST_IDENTIFIER);
            }

            if (parser.findBeginTag(TOTAL_VOTES)) {
                int currentAffiliationIdentifier = 0;

                while (parser.findBeginTag(SELECTION)) {
                    parser.next();
                    int affiliationId = 0;
                    int candidateId = 0;
                    String registeredName = null;
                    int partyVotes = 0;
                    int candidateVotes = 0;

                    switch (parser.getLocalName()) {
                        case AFFILIATION_IDENTIFIER:
                            affiliationId = parser.getIntegerAttributeValue(null, ID, 0);
                            currentAffiliationIdentifier = affiliationId;

                            if (parser.findBeginTag(REGISTERED_NAME)) {
                                registeredName = parser.getElementText().trim();
                                constituencyVotesData.put(REGISTERED_NAME, registeredName);
                                parser.findAndAcceptEndTag(REGISTERED_NAME);
                            }
                            parser.findAndAcceptEndTag(AFFILIATION_IDENTIFIER);

                            if (parser.findBeginTag(VALID_VOTES)) {
                                partyVotes = Integer.parseInt(parser.getElementText().trim());
                                parser.findAndAcceptEndTag(VALID_VOTES);
                            }
                            break;

                        case CANDIDATE:
                            affiliationId = currentAffiliationIdentifier;
                            if (parser.findBeginTag(CANDIDATE_IDENTIFIER)) {
                                candidateId = parser.getIntegerAttributeValue(null, ID, 0);
                            }

                            parser.findAndAcceptEndTag(CANDIDATE);

                            if (parser.findBeginTag(VALID_VOTES)) {
                                candidateVotes = Integer.parseInt(parser.getElementText().trim());
                                parser.findAndAcceptEndTag(VALID_VOTES);
                            }

                            break;

                        default:
                            LOG.warning("Unknown element [%s] found!".formatted(parser.getLocalName()));
                    }


                    if (affiliationId > 0 || candidateId >= 0 || candidateVotes >= 0) {

                        constituencyVotesData.put(CONTEST_IDENTIFIER, String.valueOf(contestId));
                        constituencyVotesData.put(CONTEST_NAME, contestName);
                        constituencyVotesData.put(AFFILIATION_IDENTIFIER, String.valueOf(affiliationId));
                        constituencyVotesData.put(VALID_PARTY_VOTES, String.valueOf(partyVotes));
                        constituencyVotesData.put(CANDIDATE_IDENTIFIER, String.valueOf(candidateId));
                        constituencyVotesData.put(VALID_CANDIDATE_VOTES, String.valueOf(candidateVotes));

                        transformer.registerConstituencyVotes(constituencyVotesData);
                    }

                }
                parser.findAndAcceptEndTag(SELECTION);
            }
            parser.findAndAcceptEndTag(TOTAL_VOTES);
        }
        // **Skip reportingunit als die voorkomt**
        while (parser.findBeginTag(REPORTING_UNIT_VOTES)) {
            parser.findAndAcceptEndTag(REPORTING_UNIT_VOTES);
        }
        parser.findAndAcceptEndTag(CONTEST);
    }

    private void processReportingUnit(Map<String, String> electionData, XMLParser parser) throws XMLStreamException {
        LOG.fine("Started processing reporting unit");

        try {
            if (parser.findBeginTag(REPORTING_UNIT_VOTES)) {
                String reportingUnitId = null;
                String reportingUnitName = null;
                String zipCode = NO_ZIPCODE;
                String residence = null;

                if (parser.findBeginTag(REPORTING_UNIT_IDENTIFIER)) {
                    reportingUnitId = parser.getAttributeValue(null, ID);
                    reportingUnitName = parser.getElementText();

                    LOG.fine("Processing reporting unit: ID=%s, Name=%s".formatted(reportingUnitId, reportingUnitName));

                    if (reportingUnitName.contains(",")) {
                        String[] parts = reportingUnitName.split(",");
                        if (parts.length > 1) {
                            residence = parts[1].trim();
                        }
                    }

                    parser.findAndAcceptEndTag(REPORTING_UNIT_IDENTIFIER);
                    int postCodeIndex = reportingUnitName.indexOf("(postcode:");
                    if (postCodeIndex >= 0) {
                        int postCodeEndIndex = reportingUnitName.indexOf(')', postCodeIndex);
                        if (postCodeEndIndex > postCodeIndex) {
                            zipCode = reportingUnitName.substring(postCodeIndex + 10, postCodeEndIndex).replace(" ", "").toUpperCase();
                            reportingUnitName = reportingUnitName.substring(0, postCodeIndex).trim() + reportingUnitName.substring(postCodeEndIndex + 1).trim();
                            LOG.fine("Extracted postcode: %s".formatted(zipCode));
                        }
                    }
                }

                if (reportingUnitName != null && reportingUnitName.startsWith("Stembureau Stembureau")) {
                    reportingUnitName = reportingUnitName.replaceFirst("Stembureau ", "").trim();
                }

                Map<String, String> reportingUnitData = new HashMap<>(electionData);
                reportingUnitData.put(REPORTING_UNIT_IDENTIFIER, reportingUnitId);
                reportingUnitData.put(REPORTING_UNIT_NAME, reportingUnitName);
                reportingUnitData.put(ZIPCODE, zipCode);

                int affiliationId = 0;
                while (parser.getLocalName().equals(SELECTION)) {
                    parser.next();
                    switch (parser.getLocalName()) {
                        case AFFILIATION_IDENTIFIER:
                            affiliationId = parser.getIntegerAttributeValue(null, ID, 0);
                            LOG.fine("Affiliation ID: %d".formatted(affiliationId));
                            parser.findAndAcceptEndTag(AFFILIATION_IDENTIFIER);

                            if (parser.findBeginTag(VALID_VOTES)) {
                                parser.findAndAcceptEndTag(VALID_VOTES);
                            }
                            reportingUnitData.put(AFFILIATION_IDENTIFIER, String.valueOf(affiliationId));
                            break;

                        case CANDIDATE:
                            int candidateId = 0;
                            if (parser.findBeginTag(CANDIDATE_IDENTIFIER)) {
                                candidateId = parser.getIntegerAttributeValue(null, ID, 0);
                            }

                            parser.findAndAcceptEndTag(CANDIDATE);

                            if (parser.findBeginTag(VALID_VOTES)) {
                                int voteCount = Integer.parseInt(parser.getElementText());
                                parser.findAndAcceptEndTag(VALID_VOTES);

                                LOG.fine("Registering vote: candidate=%d, affiliation=%d, votes=%d, unit=%s"
                                        .formatted(candidateId, affiliationId, voteCount, reportingUnitName));

                                reportingUnitData.put(CANDIDATE_IDENTIFIER, String.valueOf(candidateId));
                                reportingUnitData.put(VALID_VOTES, String.valueOf(voteCount));

                                transformer.registerUnitVotes(reportingUnitData);
                                transformer.registerVotes(reportingUnitData);
                            } else {
                                LOG.warning("Missing %s tag, unable to register votes for candidate %d of affiliation %d within reporting unit %s."
                                        .formatted(VALID_VOTES, candidateId, affiliationId, reportingUnitName));
                            }
                            break;

                        default:
                            LOG.warning("Unknown element [%s] found in reporting station.".formatted(parser.getLocalName()));
                    }

                    parser.findAndAcceptEndTag(SELECTION);
                }

                parser.findAndAcceptEndTag(REPORTING_UNIT_VOTES);
                LOG.fine("Finished processing reporting unit: %s".formatted(reportingUnitName));
            }
        } catch (Exception e) {
            LOG.severe("Error while processing reporting unit: " + e.getMessage());
            throw new XMLStreamException("Failed to process reporting unit: " + e.getMessage(), e);
        }
    }
}