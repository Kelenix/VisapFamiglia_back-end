import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AdminService, GlobalStatistics } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.css']
})
export class AdminDashboardComponent implements OnInit {
  stats: GlobalStatistics | null = null;
  isLoading = true;
  error: string | null = null;
  pendingContactCount = 0;
  pendingExamCount = 0;

  constructor(
    private http: HttpClient,
    private adminService: AdminService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loadData();
    this.loadContactCounts();
    this.loadExamCounts();
  }

  loadData() {
    this.isLoading = true;
    this.error = null;

    // Charger les statistiques globales
    this.adminService.getGlobalStatistics().subscribe({
      next: (stats: GlobalStatistics) => {
        this.stats = stats;
        this.isLoading = false;
      },
      error: (error: any) => {
        this.error = 'Erreur lors du chargement des statistiques';
        console.error('Erreur stats:', error);
        this.isLoading = false;
      }
    });
  }

  loadContactCounts() {
    this.http.get<any>(`${environment.apiUrl}/contact-requests/counts`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (c) => this.pendingContactCount = c.pending || 0,
      error: () => {}
    });
  }

  loadExamCounts() {
    this.http.get<any>(`${environment.apiUrl}/exam-assistance/counts`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (c) => this.pendingExamCount = c.PENDING || 0,
      error: () => {}
    });
  }

  getCompletionPercentage(): number {
    if (!this.stats || this.stats.dossiers.total === 0) return 0;
    return Math.round((this.stats.dossiers.approved / this.stats.dossiers.total) * 100);
  }

  getPendingPercentage(): number {
    if (!this.stats || this.stats.dossiers.total === 0) return 0;
    const pending = this.stats.dossiers.submitted + this.stats.dossiers.inReview;
    return Math.round((pending / this.stats.dossiers.total) * 100);
  }

  getRejectionPercentage(): number {
    if (!this.stats || this.stats.dossiers.total === 0) return 0;
    return Math.round((this.stats.dossiers.rejected / this.stats.dossiers.total) * 100);
  }

}
