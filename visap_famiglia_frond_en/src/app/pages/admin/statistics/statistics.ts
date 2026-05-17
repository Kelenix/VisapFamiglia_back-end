import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface CountryStats { country: string; count: number; }
interface MonthStats   { month: string;   count: number; }
interface AgentStats   { agentId: string; agentName: string; agentEmail: string; totalDossiers: number; approvedDossiers: number; inReviewDossiers: number; }

@Component({
  selector: 'app-admin-statistics',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './statistics.html',
  styleUrl: './statistics.css'
})
export class AdminStatisticsComponent implements OnInit {
  isLoading = true;
  byCountry: CountryStats[] = [];
  byMonth:   MonthStats[]   = [];
  byAgent:   AgentStats[]   = [];

  get maxCountry() { return this.byCountry.reduce((m, c) => Math.max(m, c.count), 1); }
  get maxMonth()   { return this.byMonth.reduce((m, c) => Math.max(m, c.count), 1); }
  get maxAgent()   { return this.byAgent.reduce((m, a) => Math.max(m, a.totalDossiers), 1); }

  constructor(private http: HttpClient) {}

  ngOnInit() {
    Promise.all([
      this.http.get<CountryStats[]>(`${environment.apiUrl}/admin/stats/by-country`).toPromise(),
      this.http.get<MonthStats[]>(`${environment.apiUrl}/admin/stats/by-month`).toPromise(),
      this.http.get<AgentStats[]>(`${environment.apiUrl}/admin/stats/agents`).toPromise()
    ]).then(([countries, months, agents]) => {
      this.byCountry = countries || [];
      this.byMonth   = months   || [];
      this.byAgent   = agents   || [];
      this.isLoading = false;
    }).catch(() => { this.isLoading = false; });
  }

  pct(val: number, max: number): number { return max === 0 ? 0 : Math.round((val / max) * 100); }
  formatMonth(m: string): string { if (!m) return ''; const [y, mo] = m.split('-'); const names = ['','Jan','Fév','Mar','Avr','Mai','Jun','Jul','Aoû','Sep','Oct','Nov','Déc']; return `${names[+mo] || mo} ${y}`; }
}
