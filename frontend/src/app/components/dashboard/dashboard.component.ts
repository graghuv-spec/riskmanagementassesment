import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RiskService } from '../../services/risk.service';
import { Risk } from '../../models/risk.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="dashboard">
      <h2>Dashboard</h2>
      <div class="stats">
        <div class="stat-card">
          <h3>Total Risks</h3>
          <p class="stat-value">{{ totalRisks }}</p>
        </div>
        <div class="stat-card">
          <h3>Critical Risks</h3>
          <p class="stat-value critical">{{ criticalRisks }}</p>
        </div>
        <div class="stat-card">
          <h3>Open Risks</h3>
          <p class="stat-value">{{ openRisks }}</p>
        </div>
        <div class="stat-card">
          <h3>Mitigated Risks</h3>
          <p class="stat-value success">{{ mitigatedRisks }}</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard {
      padding: 20px;
    }

    h2 {
      margin-bottom: 30px;
      color: #2c3e50;
    }

    .stats {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 20px;
    }

    .stat-card {
      background: white;
      padding: 20px;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      text-align: center;
    }

    .stat-card h3 {
      margin: 0 0 10px 0;
      color: #666;
      font-size: 14px;
      text-transform: uppercase;
    }

    .stat-value {
      font-size: 32px;
      font-weight: bold;
      margin: 0;
      color: #2c3e50;
    }

    .stat-value.critical {
      color: #e74c3c;
    }

    .stat-value.success {
      color: #27ae60;
    }
  `]
})
export class DashboardComponent implements OnInit {
  risks: Risk[] = [];
  totalRisks = 0;
  criticalRisks = 0;
  openRisks = 0;
  mitigatedRisks = 0;

  constructor(private riskService: RiskService) {}

  ngOnInit() {
    this.loadDashboardData();
  }

  loadDashboardData() {
    this.riskService.getAllRisks().subscribe(risks => {
      this.risks = risks;
      this.calculateStats();
    });
  }

  calculateStats() {
    this.totalRisks = this.risks.length;
    this.criticalRisks = this.risks.filter(r => r.level === 'CRITICAL').length;
    this.openRisks = this.risks.filter(r => r.status === 'OPEN').length;
    this.mitigatedRisks = this.risks.filter(r => r.status === 'MITIGATED').length;
  }
}
