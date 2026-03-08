import { Injectable } from '@angular/core';
import { Apollo } from 'apollo-angular';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  GET_ALL_RISKS,
  GET_RISK_BY_ID,
  GET_RISKS_BY_STATUS,
  GET_RISKS_BY_LEVEL,
  GET_HIGH_RISKS
} from '../graphql/queries/risk.queries';
import {
  CREATE_RISK,
  UPDATE_RISK,
  DELETE_RISK,
  CREATE_MITIGATION,
  UPDATE_MITIGATION,
  DELETE_MITIGATION
} from '../graphql/mutations/risk.mutations';
import { Risk, Mitigation } from '../models/risk.model';

@Injectable({
  providedIn: 'root'
})
export class RiskService {
  constructor(private apollo: Apollo) {}

  getAllRisks(): Observable<Risk[]> {
    return this.apollo.watchQuery<{ getAllRisks: Risk[] }>({
      query: GET_ALL_RISKS
    }).valueChanges.pipe(
      map(result => result.data.getAllRisks)
    );
  }

  getRiskById(id: string): Observable<Risk> {
    return this.apollo.watchQuery<{ getRiskById: Risk }>({
      query: GET_RISK_BY_ID,
      variables: { id }
    }).valueChanges.pipe(
      map(result => result.data.getRiskById)
    );
  }

  getRisksByStatus(status: string): Observable<Risk[]> {
    return this.apollo.watchQuery<{ getRisksByStatus: Risk[] }>({
      query: GET_RISKS_BY_STATUS,
      variables: { status }
    }).valueChanges.pipe(
      map(result => result.data.getRisksByStatus)
    );
  }

  getRisksByLevel(level: string): Observable<Risk[]> {
    return this.apollo.watchQuery<{ getRisksByLevel: Risk[] }>({
      query: GET_RISKS_BY_LEVEL,
      variables: { level }
    }).valueChanges.pipe(
      map(result => result.data.getRisksByLevel)
    );
  }

  getHighRisks(minScore: number): Observable<Risk[]> {
    return this.apollo.watchQuery<{ getHighRisks: Risk[] }>({
      query: GET_HIGH_RISKS,
      variables: { minScore }
    }).valueChanges.pipe(
      map(result => result.data.getHighRisks)
    );
  }

  createRisk(risk: Partial<Risk>): Observable<Risk> {
    return this.apollo.mutate<{ createRisk: Risk }>({
      mutation: CREATE_RISK,
      variables: {
        name: risk.name,
        description: risk.description,
        level: risk.level,
        probability: risk.probability,
        impact: risk.impact,
        createdBy: risk.createdBy
      },
      refetchQueries: [{
        query: GET_ALL_RISKS
      }]
    }).pipe(
      map(result => result.data!.createRisk)
    );
  }

  updateRisk(id: string, risk: Partial<Risk>): Observable<Risk> {
    return this.apollo.mutate<{ updateRisk: Risk }>({
      mutation: UPDATE_RISK,
      variables: {
        id,
        name: risk.name,
        description: risk.description,
        level: risk.level,
        status: risk.status,
        probability: risk.probability,
        impact: risk.impact,
        lastModifiedBy: risk.lastModifiedBy
      },
      refetchQueries: [{
        query: GET_ALL_RISKS
      }]
    }).pipe(
      map(result => result.data!.updateRisk)
    );
  }

  deleteRisk(id: string): Observable<boolean> {
    return this.apollo.mutate<{ deleteRisk: boolean }>({
      mutation: DELETE_RISK,
      variables: { id },
      refetchQueries: [{
        query: GET_ALL_RISKS
      }]
    }).pipe(
      map(result => result.data!.deleteRisk)
    );
  }

  createMitigation(mitigation: Partial<Mitigation>): Observable<Mitigation> {
    return this.apollo.mutate<{ createMitigation: Mitigation }>({
      mutation: CREATE_MITIGATION,
      variables: {
        riskId: mitigation.riskId,
        strategy: mitigation.strategy,
        description: mitigation.description,
        owner: mitigation.owner,
        dueDate: mitigation.dueDate?.toISOString()
      }
    }).pipe(
      map(result => result.data!.createMitigation)
    );
  }

  updateMitigation(id: string, mitigation: Partial<Mitigation>): Observable<Mitigation> {
    return this.apollo.mutate<{ updateMitigation: Mitigation }>({
      mutation: UPDATE_MITIGATION,
      variables: {
        id,
        strategy: mitigation.strategy,
        description: mitigation.description,
        status: mitigation.status,
        owner: mitigation.owner,
        dueDate: mitigation.dueDate?.toISOString()
      }
    }).pipe(
      map(result => result.data!.updateMitigation)
    );
  }

  deleteMitigation(id: string): Observable<boolean> {
    return this.apollo.mutate<{ deleteMitigation: boolean }>({
      mutation: DELETE_MITIGATION,
      variables: { id }
    }).pipe(
      map(result => result.data!.deleteMitigation)
    );
  }
}
