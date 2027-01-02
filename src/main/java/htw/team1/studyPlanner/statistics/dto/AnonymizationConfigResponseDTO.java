package htw.team1.studyPlanner.statistics.dto;

import java.time.Instant;

// Antwort fuer GET/PUT /admin/anonymization-config
public record AnonymizationConfigResponseDTO(int minGroupSize, Instant updatedAt)
{}