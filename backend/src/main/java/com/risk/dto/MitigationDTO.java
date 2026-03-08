package com.risk.dto;

import com.risk.model.Mitigation;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MitigationDTO {

    private Long id;
    private Long riskId;
    private String strategy;
    private String description;
    private String status;
    private String owner;
    private LocalDateTime dueDate;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;

    public static MitigationDTO fromEntity(Mitigation mitigation) {
        return MitigationDTO.builder()
                .id(mitigation.getId())
                .riskId(mitigation.getRisk().getId())
                .strategy(mitigation.getStrategy())
                .description(mitigation.getDescription())
                .status(mitigation.getStatus().toString())
                .owner(mitigation.getOwner())
                .dueDate(mitigation.getDueDate())
                .createdDate(mitigation.getCreatedDate())
                .lastModifiedDate(mitigation.getLastModifiedDate())
                .build();
    }
}
