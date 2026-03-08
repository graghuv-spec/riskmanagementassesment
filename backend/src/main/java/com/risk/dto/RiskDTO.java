package com.risk.dto;

import com.risk.model.Risk;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskDTO {

    private Long id;
    private String name;
    private String description;
    private String level;
    private String status;
    private Integer probability;
    private Integer impact;
    private Integer riskScore;
    private String createdBy;
    private LocalDateTime createdDate;
    private String lastModifiedBy;
    private LocalDateTime lastModifiedDate;
    private Set<MitigationDTO> mitigations;

    public static RiskDTO fromEntity(Risk risk) {
        return RiskDTO.builder()
                .id(risk.getId())
                .name(risk.getName())
                .description(risk.getDescription())
                .level(risk.getLevel().toString())
                .status(risk.getStatus().toString())
                .probability(risk.getProbability())
                .impact(risk.getImpact())
                .riskScore(risk.getRiskScore())
                .createdBy(risk.getCreatedBy())
                .createdDate(risk.getCreatedDate())
                .lastModifiedBy(risk.getLastModifiedBy())
                .lastModifiedDate(risk.getLastModifiedDate())
                .build();
    }
}
