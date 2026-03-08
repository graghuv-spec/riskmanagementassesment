package com.risk.service;

import com.risk.dto.RiskDTO;
import com.risk.model.Risk;
import com.risk.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskService {

    private final RiskRepository riskRepository;

    public RiskDTO createRisk(String name, String description, String level, Integer probability, Integer impact, String createdBy) {
        Risk risk = Risk.builder()
                .name(name)
                .description(description)
                .level(Risk.RiskLevel.valueOf(level))
                .status(Risk.RiskStatus.OPEN)
                .probability(probability)
                .impact(impact)
                .createdBy(createdBy)
                .build();

        Risk savedRisk = riskRepository.save(risk);
        return RiskDTO.fromEntity(savedRisk);
    }

    public RiskDTO updateRisk(Long id, String name, String description, String level, String status,
                              Integer probability, Integer impact, String lastModifiedBy) {
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Risk not found with id: " + id));

        risk.setName(name);
        risk.setDescription(description);
        risk.setLevel(Risk.RiskLevel.valueOf(level));
        risk.setStatus(Risk.RiskStatus.valueOf(status));
        risk.setProbability(probability);
        risk.setImpact(impact);
        risk.setLastModifiedBy(lastModifiedBy);

        Risk updatedRisk = riskRepository.save(risk);
        return RiskDTO.fromEntity(updatedRisk);
    }

    public RiskDTO getRiskById(Long id) {
        Risk risk = riskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Risk not found with id: " + id));
        return RiskDTO.fromEntity(risk);
    }

    public List<RiskDTO> getAllRisks() {
        return riskRepository.findAll()
                .stream()
                .map(RiskDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<RiskDTO> getRisksByStatus(String status) {
        return riskRepository.findByStatus(Risk.RiskStatus.valueOf(status))
                .stream()
                .map(RiskDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<RiskDTO> getRisksByLevel(String level) {
        return riskRepository.findByLevel(Risk.RiskLevel.valueOf(level))
                .stream()
                .map(RiskDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<RiskDTO> getHighRisks(Integer minScore) {
        return riskRepository.findHighRiskItems(minScore)
                .stream()
                .map(RiskDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public void deleteRisk(Long id) {
        riskRepository.deleteById(id);
    }
}
