package com.risk.graphql;

import com.risk.dto.RiskDTO;
import com.risk.dto.MitigationDTO;
import com.risk.service.RiskService;
import com.risk.service.MitigationService;
import graphql.kickstart.tools.GraphQLQueryResolver;
import graphql.kickstart.tools.GraphQLMutationResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RiskGraphQLResolver implements GraphQLQueryResolver, GraphQLMutationResolver {

    private final RiskService riskService;
    private final MitigationService mitigationService;

    // Risk Queries
    public List<RiskDTO> getAllRisks() {
        return riskService.getAllRisks();
    }

    public RiskDTO getRiskById(String id) {
        return riskService.getRiskById(Long.parseLong(id));
    }

    public List<RiskDTO> getRisksByStatus(String status) {
        return riskService.getRisksByStatus(status);
    }

    public List<RiskDTO> getRisksByLevel(String level) {
        return riskService.getRisksByLevel(level);
    }

    public List<RiskDTO> getHighRisks(Integer minScore) {
        return riskService.getHighRisks(minScore);
    }

    // Mitigation Queries
    public MitigationDTO getMitigationById(String id) {
        return mitigationService.getMitigationById(Long.parseLong(id));
    }

    public List<MitigationDTO> getMitigationsByRiskId(String riskId) {
        return mitigationService.getMitigationsByRiskId(Long.parseLong(riskId));
    }

    public List<MitigationDTO> getMitigationsByStatus(String status) {
        return mitigationService.getMitigationsByStatus(status);
    }

    // Risk Mutations
    public RiskDTO createRisk(String name, String description, String level, Integer probability, Integer impact, String createdBy) {
        return riskService.createRisk(name, description, level, probability, impact, createdBy);
    }

    public RiskDTO updateRisk(String id, String name, String description, String level, String status, Integer probability, Integer impact, String lastModifiedBy) {
        return riskService.updateRisk(Long.parseLong(id), name, description, level, status, probability, impact, lastModifiedBy);
    }

    public Boolean deleteRisk(String id) {
        try {
            riskService.deleteRisk(Long.parseLong(id));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Mitigation Mutations
    public MitigationDTO createMitigation(String riskId, String strategy, String description, String owner, String dueDate) {
        LocalDateTime dueDateParsed = dueDate != null ? LocalDateTime.parse(dueDate, DateTimeFormatter.ISO_DATE_TIME) : null;
        return mitigationService.createMitigation(Long.parseLong(riskId), strategy, description, owner, dueDateParsed);
    }

    public MitigationDTO updateMitigation(String id, String strategy, String description, String status, String owner, String dueDate) {
        LocalDateTime dueDateParsed = dueDate != null ? LocalDateTime.parse(dueDate, DateTimeFormatter.ISO_DATE_TIME) : null;
        return mitigationService.updateMitigation(Long.parseLong(id), strategy, description, status, owner, dueDateParsed);
    }

    public Boolean deleteMitigation(String id) {
        try {
            mitigationService.deleteMitigation(Long.parseLong(id));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
