package com.risk.service;

import com.risk.dto.MitigationDTO;
import com.risk.model.Mitigation;
import com.risk.model.Risk;
import com.risk.repository.MitigationRepository;
import com.risk.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MitigationService {

    private final MitigationRepository mitigationRepository;
    private final RiskRepository riskRepository;

    public MitigationDTO createMitigation(Long riskId, String strategy, String description, String owner, LocalDateTime dueDate) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new RuntimeException("Risk not found with id: " + riskId));

        Mitigation mitigation = Mitigation.builder()
                .risk(risk)
                .strategy(strategy)
                .description(description)
                .owner(owner)
                .dueDate(dueDate)
                .build();

        Mitigation savedMitigation = mitigationRepository.save(mitigation);
        return MitigationDTO.fromEntity(savedMitigation);
    }

    public MitigationDTO updateMitigation(Long id, String strategy, String description, String status, String owner, LocalDateTime dueDate) {
        Mitigation mitigation = mitigationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mitigation not found with id: " + id));

        mitigation.setStrategy(strategy);
        mitigation.setDescription(description);
        mitigation.setStatus(Mitigation.MitigationStatus.valueOf(status));
        mitigation.setOwner(owner);
        mitigation.setDueDate(dueDate);

        Mitigation updatedMitigation = mitigationRepository.save(mitigation);
        return MitigationDTO.fromEntity(updatedMitigation);
    }

    public MitigationDTO getMitigationById(Long id) {
        Mitigation mitigation = mitigationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mitigation not found with id: " + id));
        return MitigationDTO.fromEntity(mitigation);
    }

    public List<MitigationDTO> getMitigationsByRiskId(Long riskId) {
        return mitigationRepository.findByRiskId(riskId)
                .stream()
                .map(MitigationDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<MitigationDTO> getMitigationsByStatus(String status) {
        return mitigationRepository.findByStatus(Mitigation.MitigationStatus.valueOf(status))
                .stream()
                .map(MitigationDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public void deleteMitigation(Long id) {
        mitigationRepository.deleteById(id);
    }
}
