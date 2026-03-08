import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { RiskService } from '../../../services/risk.service';
import { Risk } from '../../../models/risk.model';

@Component({
  selector: 'app-risk-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="risk-list">
      <div class="header">
        <h2>Risks</h2>
        <button class="btn btn-primary">Add New Risk</button>
      </div>

      <div class="filters">
        <select (change)="filterByStatus($event)" class="filter-select">
          <option value="">All Status</option>
          <option value="OPEN">Open</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="MITIGATED">Mitigated</option>
          <option value="CLOSED">Closed</option>
        </select>

        <select (change)="filterByLevel($event)" class="filter-select">
          <option value="">All Levels</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="CRITICAL">Critical</option>
        </select>
      </div>

      <div class="table-container">
        <table class="risks-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Level</th>
              <th>Status</th>
              <th>Probability</th>
              <th>Impact</th>
              <th>Risk Score</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let risk of risks" [ngClass]="'level-' + risk.level.toLowerCase()">
              <td><a [routerLink]="['/risks', risk.id]">{{ risk.name }}</a></td>
              <td><span class="badge">{{ risk.level }}</span></td>
              <td><span class="status" [ngClass]="'status-' + risk.status.toLowerCase()">{{ risk.status }}</span></td>
              <td>{{ risk.probability }}/5</td>
              <td>{{ risk.impact }}/5</td>
              <td><strong>{{ risk.riskScore }}</strong></td>
              <td>
                <button class="btn btn-sm btn-info">View</button>
                <button class="btn btn-sm btn-warning">Edit</button>
                <button class="btn btn-sm btn-danger">Delete</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .risk-list {
      padding: 20px;
    }

    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
    }

    .filters {
      display: flex;
      gap: 15px;
      margin-bottom: 20px;
    }

    .filter-select {
      padding: 8px 12px;
      border: 1px solid #ddd;
      border-radius: 4px;
      font-size: 14px;
    }

    .table-container {
      background: white;
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }

    .risks-table {
      width: 100%;
      border-collapse: collapse;
    }

    .risks-table thead {
      background-color: #f8f9fa;
      border-bottom: 2px solid #dee2e6;
    }

    .risks-table th {
      padding: 15px;
      text-align: left;
      font-weight: 600;
      color: #495057;
    }

    .risks-table td {
      padding: 15px;
      border-bottom: 1px solid #dee2e6;
    }

    .risks-table a {
      color: #007bff;
      text-decoration: none;
    }

    .risks-table a:hover {
      text-decoration: underline;
    }

    .badge {
      display: inline-block;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 600;
    }

    .level-critical .badge { background: #e74c3c; color: white; }
    .level-high .badge { background: #e67e22; color: white; }
    .level-medium .badge { background: #f39c12; color: white; }
    .level-low .badge { background: #27ae60; color: white; }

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

    .btn {
      padding: 6px 12px;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      font-size: 12px;
      margin-right: 5px;
      transition: all 0.3s ease;
    }

    .btn-primary { background: #3498db; color: white; }
    .btn-primary:hover { background: #2980b9; }

    .btn-sm { padding: 4px 8px; font-size: 11px; }
    .btn-info { background: #3498db; color: white; }
    .btn-warning { background: #f39c12; color: white; }
    .btn-danger { background: #e74c3c; color: white; }

    h2 {
      margin: 0;
      color: #2c3e50;
    }
  `]
})
export class RiskListComponent implements OnInit {
  risks: Risk[] = [];

  constructor(private riskService: RiskService) {}

  ngOnInit() {
    this.loadRisks();
  }

  loadRisks() {
    this.riskService.getAllRisks().subscribe(risks => {
      this.risks = risks;
    });
  }

  filterByStatus(event: any) {
    const status = event.target.value;
    if (status) {
      this.riskService.getRisksByStatus(status).subscribe(risks => {
        this.risks = risks;
      });
    } else {
      this.loadRisks();
    }
  }

  filterByLevel(event: any) {
    const level = event.target.value;
    if (level) {
      this.riskService.getRisksByLevel(level).subscribe(risks => {
        this.risks = risks;
      });
    } else {
      this.loadRisks();
    }
  }
}
