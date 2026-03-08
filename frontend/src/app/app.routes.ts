import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { RiskListComponent } from './components/risk/risk-list/risk-list.component';
import { RiskDetailComponent } from './components/risk/risk-detail/risk-detail.component';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'risks', component: RiskListComponent },
  { path: 'risks/:id', component: RiskDetailComponent },
  { path: '**', redirectTo: '/dashboard' }
];
