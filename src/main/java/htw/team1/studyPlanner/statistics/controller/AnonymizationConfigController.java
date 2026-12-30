package htw.team1.studyPlanner.statistics.controller;

import htw.team1.studyPlanner.statistics.dto.AnonymizationConfigRequestDTO;
import htw.team1.studyPlanner.statistics.dto.AnonymizationConfigResponseDTO;
import htw.team1.studyPlanner.statistics.entity.AnonymizationConfig;
import htw.team1.studyPlanner.statistics.service.AnonymizationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/anonymization-config")
public class AnonymizationConfigController
{

    private final Logger LOG = LoggerFactory.getLogger(getClass());

    private final AnonymizationService anonymizationService;

    public AnonymizationConfigController(AnonymizationService anonymizationService)
    {
        this.anonymizationService = anonymizationService;
    }

    // GET /admin/anonymization-config - zeigt die aktuelle Mindestgruppengroesse
    // 200 OK | 403 keine ADMIN-Rolle
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnonymizationConfigResponseDTO> getConfig()
    {
        LOG.info("Anonymisierungs-Konfiguration wird abgerufen");

        AnonymizationConfig config = anonymizationService.getConfig();
        return ResponseEntity.ok(new AnonymizationConfigResponseDTO(config.getMinGroupSize(), config.getUpdatedAt()));
    }

    // PUT /admin/anonymization-config - aendert den K-Schwellwert, gilt sofort
    // 200 OK | 400 ungueltiger Wert | 403 keine ADMIN-Rolle
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnonymizationConfigResponseDTO> updateConfig(@Valid @RequestBody AnonymizationConfigRequestDTO request)
    {
        LOG.info("Mindestgruppengroesse wird geaendert auf: {}", request.minGroupSize());

        AnonymizationConfig config = anonymizationService.setMinGroupSize(request.minGroupSize());
        return ResponseEntity.ok(new AnonymizationConfigResponseDTO(config.getMinGroupSize(), config.getUpdatedAt()));
    }
}