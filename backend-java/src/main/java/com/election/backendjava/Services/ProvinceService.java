package com.election.backendjava.Services;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProvinceService {
    private final DutchElectionTransformer transformer;

    public ProvinceService(DutchElectionTransformer transformer) {
        this.transformer = transformer;
    }

    private static final Map<String, String> provinces = Map.ofEntries(
            Map.entry("Amsterdam", "Noord-Holland"),
            Map.entry("Haarlem", "Noord-Holland"),
            Map.entry("Den Helder", "Noord-Holland"),
            Map.entry("Rotterdam", "Zuid-Holland"),
            Map.entry("Den Haag", "Zuid-Holland"),
            Map.entry("Leiden", "Zuid-Holland"),
            Map.entry("Dordrecht", "Zuid-Holland"),
            Map.entry("Utrecht", "Utrecht"),
            Map.entry("Zwolle", "Overijssel"),
            Map.entry("Lelystad", "Flevoland"),
            Map.entry("Assen", "Drenthe"),
            Map.entry("Groningen", "Groningen"),
            Map.entry("Leeuwarden", "Friesland"),
            Map.entry("Middelburg", "Zeeland"),
            Map.entry("Tilburg", "Noord-Brabant"),
            Map.entry("’s-Hertogenbosch", "Noord-Brabant"),
            Map.entry("Nijmegen", "Gelderland"),
            Map.entry("Arnhem", "Gelderland"),
            Map.entry("Maastricht", "Limburg"),
            Map.entry("Bonaire", "Caribisch Nederland")
    );

    public Map<String, List<Map<String, Object>>> getConstituencyGroupedByProvince() {
        Map<String, List<Map<String, Object>>> provinceMap = new HashMap<>();

        for (Constituency c : transformer.getConstituencyVotes()) {
            if (c.getCandidateIdentifier() != 0) continue;  // Kandidaten stemmen negeren, alleen partij stemmen

            String constituency = c.getContestName();
            String province = provinces.getOrDefault(constituency, "onbekend");

            // Map voor het groeperen van partijstemmen per provincie
            String uniqueKey = province + "_" + c.getAffiliationIdentifier(); // Unieke key voor provincie en partij

            Map<String, Object> data = new HashMap<>();
            data.put("registeredName", c.getRegisteredName());
            data.put("affiliationIdentifier", c.getAffiliationIdentifier());
            data.put("validPartyVotes", c.getValidPartyVotes());
            data.put("contestName", c.getContestName());

            // Als provincie al bestaat in de map, voeg de stemmen samen
            if (provinceMap.containsKey(province)) {
                List<Map<String, Object>> provinceVotes = provinceMap.get(province);
                boolean partyFound = false;
                for (Map<String, Object> partyData : provinceVotes) {
                    if (partyData.get("affiliationIdentifier").equals(c.getAffiliationIdentifier())) {
                        // Als partij al in de provincie bestaat, voeg de stemmen toe
                        int currentVotes = (int) partyData.get("validPartyVotes");
                        partyData.put("validPartyVotes", currentVotes + c.getValidPartyVotes());
                        partyFound = true;
                        break;
                    }
                }
                // Als de partij nog niet is toegevoegd, voeg het dan toe
                if (!partyFound) {
                    provinceVotes.add(data);
                }
            } else {
                // Voeg nieuwe provincie en partij toe
                provinceMap.put(province, new ArrayList<>(List.of(data)));
            }
        }
        return provinceMap;
    }
}
