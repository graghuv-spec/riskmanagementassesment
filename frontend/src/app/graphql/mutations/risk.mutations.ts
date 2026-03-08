import { gql } from 'apollo-angular';

export const CREATE_RISK = gql`
  mutation CreateRisk($name: String!, $description: String, $level: String!, $probability: Int!, $impact: Int!, $createdBy: String!) {
    createRisk(
      name: $name
      description: $description
      level: $level
      probability: $probability
      impact: $impact
      createdBy: $createdBy
    ) {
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

export const UPDATE_RISK = gql`
  mutation UpdateRisk($id: ID!, $name: String!, $description: String, $level: String!, $status: String!, $probability: Int!, $impact: Int!, $lastModifiedBy: String!) {
    updateRisk(
      id: $id
      name: $name
      description: $description
      level: $level
      status: $status
      probability: $probability
      impact: $impact
      lastModifiedBy: $lastModifiedBy
    ) {
      id
      name
      description
      level
      status
      probability
      impact
      riskScore
      createdBy
      lastModifiedBy
      lastModifiedDate
    }
  }
`;

export const DELETE_RISK = gql`
  mutation DeleteRisk($id: ID!) {
    deleteRisk(id: $id)
  }
`;

export const CREATE_MITIGATION = gql`
  mutation CreateMitigation($riskId: ID!, $strategy: String!, $description: String, $owner: String, $dueDate: String) {
    createMitigation(
      riskId: $riskId
      strategy: $strategy
      description: $description
      owner: $owner
      dueDate: $dueDate
    ) {
      id
      riskId
      strategy
      description
      status
      owner
      dueDate
      createdDate
    }
  }
`;

export const UPDATE_MITIGATION = gql`
  mutation UpdateMitigation($id: ID!, $strategy: String!, $description: String, $status: String!, $owner: String, $dueDate: String) {
    updateMitigation(
      id: $id
      strategy: $strategy
      description: $description
      status: $status
      owner: $owner
      dueDate: $dueDate
    ) {
      id
      riskId
      strategy
      description
      status
      owner
      dueDate
      lastModifiedDate
    }
  }
`;

export const DELETE_MITIGATION = gql`
  mutation DeleteMitigation($id: ID!) {
    deleteMitigation(id: $id)
  }
`;
