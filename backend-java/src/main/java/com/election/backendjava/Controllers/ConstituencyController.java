package com.election.backendjava.Controllers;

import com.election.backendjava.Models.Constituency;
import com.election.backendjava.Services.ConstituencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.stream.Collectors;

import java.util.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/constituency")
public class ConstituencyController {

    private final ConstituencyService constituencyService;

    public ConstituencyController(ConstituencyService constituencyService) {
        this.constituencyService = constituencyService;
    }

    @GetMapping("")
    public List<Constituency> getAll() {
        // Haal alle stemmen op
        List<Constituency> constituencyVotes = constituencyService.getConstituencyVotes();

        // Set voor het bijhouden van al verwerkte partijen
        Set<String> seenParties = new HashSet<>();

        // Filter duplicaten op basis van 'RegisteredName'
        List<Constituency> filteredVotes = constituencyVotes.stream()
                .filter(constituency -> {
                    String registeredName = constituency.getRegisteredName();
                    if (seenParties.contains(registeredName)) {
                        return false; // Verwijder dubbele stemmen voor dezelfde partij
                    }
                    seenParties.add(registeredName);
                    return true; // Voeg de partij toe als het de eerste keer is
                })
                .collect(Collectors.toList()); // Zet de stream om naar een lijst

        return filteredVotes;
    }
}