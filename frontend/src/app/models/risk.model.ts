export interface Risk {
  id: string;
  name: string;
  description?: string;
  level: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: 'OPEN' | 'IN_PROGRESS' | 'MITIGATED' | 'CLOSED';
  probability: number;
  impact: number;
  riskScore: number;
  createdBy?: string;
  createdDate?: Date;
  lastModifiedBy?: string;
  lastModifiedDate?: Date;
  mitigations?: Mitigation[];
}

export interface Mitigation {
  id: string;
  riskId: string;
  strategy: string;
  description?: string;
  status: 'PLANNED' | 'IN_PROGRESS' | 'COMPLETED' | 'ON_HOLD';
  owner?: string;
  dueDate?: Date;
  createdDate?: Date;
  lastModifiedDate?: Date;
}

export interface RiskFilter {
  status?: string;
  level?: string;
  minScore?: number;
}
