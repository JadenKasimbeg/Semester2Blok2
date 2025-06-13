package com.election.backendjava.Services;

import com.election.backendjava.Models.ReportingStation;
import com.election.backendjava.Utils.DutchElectionTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReportingStationServiceTest {

    private ReportingStationService service;
    private DutchElectionTransformer transformer;

    @BeforeEach
    public void setUp() {
        transformer = mock(DutchElectionTransformer.class);
        service = new ReportingStationService(transformer);
    }

    @Test
    public void testMergingStationsWithSameKey() {
        ArrayList<ReportingStation> input = new ArrayList<>(List.of(
                new ReportingStation("1", "P1", "Station A", "1234AB", "Party A", 100, "Amsterdam", "E1"),
                new ReportingStation("2", "P1", "Station A", "1234AB", "Party A", 150, "Amsterdam", "E1")
        ));

        when(transformer.getReportingStations()).thenReturn(input);

        List<ReportingStation> result = service.getMergedReportingStations();
        assertEquals(1, result.size());
        assertEquals(250, result.get(0).getVotes());
    }

    @Test
    public void testDistinctStations() {
        ArrayList<ReportingStation> input = new ArrayList<>(List.of(
                new ReportingStation("1", "P1", "Station A", "1234AB", "Party A", 80, "Utrecht", "E1"),
                new ReportingStation("2", "P2", "Station B", "5678CD", "Party B", 200, "Eindhoven", "E1")
        ));

        when(transformer.getReportingStations()).thenReturn(input);

        List<ReportingStation> result = service.getMergedReportingStations();
        assertEquals(2, result.size());
    }

    @Test
    public void testEmptyList() {
        when(transformer.getReportingStations()).thenReturn(new ArrayList<>());

        List<ReportingStation> result = service.getMergedReportingStations();
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetStationInArray() {
        ArrayList<ReportingStation> mockData = new ArrayList<>(List.of(
                new ReportingStation("1", "P1", "Station X", "1000AA", "Party X", 300, "Den Haag", "E1")
        ));

        when(transformer.getReportingStations()).thenReturn(mockData);

        ArrayList<ReportingStation> result = service.getReportingStations();
        assertEquals(1, result.size());
        assertEquals("Station X", result.get(0).getStationName());
    }
}
