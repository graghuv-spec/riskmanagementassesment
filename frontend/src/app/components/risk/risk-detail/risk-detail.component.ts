import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { RiskService } from '../../../services/risk.service';
import { Risk } from '../../../models/risk.model';

@Component({
  selector: 'app-risk-detail',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="risk-detail" *ngIf="risk">
      <div class="detail-header">
        <h2>{{ risk.name }}</h2>
        <button class="btn btn-primary">Edit</button>
      </div>

      <div class="detail-container">
        <div class="detail-left">
          <div class="info-card">
            <h3>Risk Information</h3>
            <div class="info-row">
              <label>Level:</label>
              <span class="badge" [ngClass]="'level-' + risk.level.toLowerCase()">{{ risk.level }}</span>
            </div>
            <div class="info-row">
              <label>Status:</label>
              <span class="status" [ngClass]="'status-' + risk.status.toLowerCase()">{{ risk.status }}</span>
            </div>
            <div class="info-row">
              <label>Probability:</label>
              <span>{{ risk.probability }}/5</span>
            </div>
            <div class="info-row">
              <label>Impact:</label>
              <span>{{ risk.impact }}/5</span>
            </div>
            <div class="info-row">
              <label>Risk Score:</label>
              <span><strong>{{ risk.riskScore }}</strong></span>
            </div>
            <div class="info-row">
              <label>Description:</label>
              <p>{{ risk.description }}</p>
            </div>
          </div>
        </div>

        <div class="detail-right">
          <div class="info-card">
            <h3>Mitigations</h3>
            <button class="btn btn-primary">Add Mitigation</button>
            <div *ngIf="risk.mitigations && risk.mitigations.length > 0" class="mitigations-list">
              <div *ngFor="let mitigation of risk.mitigations" class="mitigation-item">
                <h4>{{ mitigation.strategy }}</h4>
                <p>{{ mitigation.description }}</p>
                <p><small>Status: {{ mitigation.status }}</small></p>
              </div>
            </div>
            <p *ngIf="!risk.mitigations || risk.mitigations.length === 0" class="no-data">No mitigations yet</p>
          </div>
        </div>
      </div>
    </div>

    <div *ngIf="!risk" class="loading">
      Loading risk details...
    </div>
  `,
  styles: [`
    .risk-detail {
      padding: 20px;
    }

    .detail-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
    }

    .detail-container {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 20px;
    }

    .info-card {
      background: white;
      padding: 20px;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }

    .info-card h3 {
      margin-top: 0;
      color: #2c3e50;
      border-bottom: 2px solid #f0f0f0;
      padding-bottom: 10px;
    }

    .info-row {
      padding: 10px 0;
      display: flex;
      justify-content: space-between;
      border-bottom: 1px solid #f0f0f0;
    }

    .info-row label {
      font-weight: 600;
      color: #666;
      min-width: 120px;
    }

    .info-row p {
      margin: 10px 0 0 0;
      line-height: 1.5;
    }

    .badge {
      display: inline-block;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 600;
    }

    .level-critical { background: #e74c3c; color: white; }
    .level-high { background: #e67e22; color: white; }
    .level-medium { background: #f39c12; color: white; }
    .level-low { background: #27ae60; color: white; }

    .status {
      display: inline-block;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 600;
    }

    .status-open { background: #3498db; color: white; }
    .status-in_progress { background: #f39c12; color: white; }
    .status-mitigated { background: #27ae60; color: white; }
    .status-closed { background: #95a5a6; color: white; }

    .mitigations-list {
      margin-top: 15px;
    }

    .mitigation-item {
      background: #f8f9fa;
      padding: 10px;
      margin-bottom: 10px;
      border-radius: 4px;
      border-left: 4px solid #3498db;
    }

    .mitigation-item h4 {
      margin: 0 0 5px 0;
      color: #2c3e50;
    }

    .mitigation-item p {
      margin: 5px 0;
      font-size: 14px;
    }

    .no-data {
      color: #999;
      font-style: italic;
    }

    .btn {
      padding: 8px 16px;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      font-size: 14px;
      transition: all 0.3s ease;
    }

    .btn-primary {
      background: #3498db;
      color: white;
      width: 100%;
      margin-bottom: 15px;
    }

    .btn-primary:hover {
      background: #2980b9;
    }

    h2 {
      margin: 0;
      color: #2c3e50;
    }

    .loading {
      text-align: center;
      padding: 40px;
      color: #999;
    }

    @media (max-width: 768px) {
      .detail-container {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class RiskDetailComponent implements OnInit {
  risk: Risk | null = null;

  constructor(
    private route: ActivatedRoute,
    private riskService: RiskService
  ) {}

  ngOnInit() {
    this.route.params.subscribe(params => {
      const id = params['id'];
      this.loadRiskDetail(id);
    });
  }

  loadRiskDetail(id: string) {
    this.riskService.getRiskById(id).subscribe(risk => {
      this.risk = risk;
    });
  }
}
