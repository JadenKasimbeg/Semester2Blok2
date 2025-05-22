
package com.election.backendjava.Utils;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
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

            System.out.println("✅ CSV file loaded!");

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

            System.out.println("🔍 Example lookup: 1111 = " + getResidence("1111")); // Diemen should return here
            postcodeToCityMap.entrySet().stream().limit(10).forEach(e ->
                    System.out.println("🔑 " + e.getKey() + " -> " + e.getValue()));

        } catch (IOException e) {
            System.err.println("❌ Failed to read woonplaatsen.csv: " + e.getMessage());
        }
    }

    public String getResidence(String zipPrefix) {
        return postcodeToCityMap.get(zipPrefix);
    }
}
