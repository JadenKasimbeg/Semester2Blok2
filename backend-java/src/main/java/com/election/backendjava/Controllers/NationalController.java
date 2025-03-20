package com.election.backendjava.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/national")
public class NationalController {

    @GetMapping
    public String testEndpoint() {
        return "Hello World!";
    }
}
