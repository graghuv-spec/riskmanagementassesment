import { gql } from 'apollo-angular';

export const GET_ALL_RISKS = gql`
  query GetAllRisks {
    getAllRisks {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      createdDate
      lastModifiedBy
      lastModifiedDate
    }
  }
`;

export const GET_RISK_BY_ID = gql`
  query GetRiskById($id: ID!) {
    getRiskById(id: $id) {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      createdDate
      lastModifiedBy
      lastModifiedDate
      mitigations {
        id
        riskId
        strategy
        description
        status
        owner
        dueDate
        createdDate
        lastModifiedDate
      }
    }
  }
`;

export const GET_RISKS_BY_STATUS = gql`
  query GetRisksByStatus($status: String!) {
    getRisksByStatus(status: $status) {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      createdDate
    }
  }
`;

export const GET_RISKS_BY_LEVEL = gql`
  query GetRisksByLevel($level: String!) {
    getRisksByLevel(level: $level) {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      createdDate
    }
  }
`;

export const GET_HIGH_RISKS = gql`
  query GetHighRisks($minScore: Int!) {
    getHighRisks(minScore: $minScore) {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      createdDate
    }
  }
`;
