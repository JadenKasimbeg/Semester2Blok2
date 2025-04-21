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
                getClass().getClassLoader().getResourceAsStream("DATASETS/georef-netherlands-postcode-pc4.csv")))) {

            if (reader == null) {
                throw new IllegalStateException("❌ Could not load postcode CSV file");
            }

            System.out.println("✅ CSV file loaded!");

            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length >= 8) {
                    String postcode = parts[2].trim(); // PC4
                    String city = parts[7].trim();     // Gemeente name

                    if (!postcode.isEmpty() && postcode.length() >= 4 && !city.isEmpty()) {
                        String prefix = postcode.substring(0, 4);
                        postcodeToCityMap.put(prefix, city);



                    }
//                    System.out.println("📦 Loaded keys: " + postcodeToCityMap.keySet());
                }
            }

            System.out.println("📌 Total postcodes loaded: " + postcodeToCityMap.size());

        } catch (IOException e) {
            System.err.println("Failed to read postcode CSV: " + e.getMessage());
        }
    }

    public String getResidence(String zipPrefix) {
        return postcodeToCityMap.get(zipPrefix);
    }
}
