package com.election.backendjava.Utils;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
public class PostcodeToResidenceMapper {

    private final Map<String, String> postcodeToCityMap = new HashMap<>();

    public PostcodeToResidenceMapper() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getClass().getClassLoader().getResourceAsStream("DATASETS/woonplaatsen.csv")))) {

            if (reader == null) {
                throw new IllegalStateException("❌ Could not load woonplaatsen.csv");
            }

            InputStream in = getClass().getClassLoader().getResourceAsStream("DATASETS/woonplaatsen.csv");

            if (in == null) {
                System.err.println("❌ woonplaatsen.csv is missing in /DATASETS!");
            } else {
                System.out.println("✅ woonplaatsen.csv found.");
            }

            String line;
            boolean header = true;

            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String rawPlaats = parts[0].trim();
                    String cleanedPlaats = rawPlaats.replaceAll("[^a-zA-Z\\s\\-']", "").trim(); // Strip symbols
                    String postcodeRange = parts[2].trim(); // Column 2: Postcode range (e.g., 1011–1096)

                    if (!postcodeRange.isEmpty() && postcodeRange.contains("–")) {
                        String startPostcode = postcodeRange.split("–")[0].trim();
                        if (startPostcode.length() >= 4 && startPostcode.matches("\\d+")) {
                            String prefix = startPostcode.substring(0, 4);
                            postcodeToCityMap.put(prefix, cleanedPlaats);
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("❌ Failed to read woonplaatsen.csv: " + e.getMessage());
        }



    }

    public String getResidence(String zipPrefix) {
        return postcodeToCityMap.get(zipPrefix);
    }
}
