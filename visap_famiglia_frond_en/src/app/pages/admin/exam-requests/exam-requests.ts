import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

export interface ExamRequest {
  id: string;
  fullName: string;
  email: string;
  whatsappNumber: string;
  countryOfResidence: string;
  examType: string;
  examTitle: string;
  message: string | null;
  status: string;
  adminNote: string | null;
  createdAt: string;
  updatedAt: string | null;
}

@Component({
  selector: 'app-exam-requests',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './exam-requests.html',
  styleUrls: ['./exam-requests.css']
})
export class ExamRequestsComponent implements OnInit {
  requests: ExamRequest[] = [];
  filteredRequests: ExamRequest[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  // Filtres
  statusFilter = 'all';
  examTypeFilter = 'all';
  searchTerm = '';

  // Compteurs
  counts = { PENDING: 0, IN_PROGRESS: 0, COMPLETED: 0, CANCELLED: 0, total: 0 };

  // Detail modal
  showDetailModal = false;
  selectedRequest: ExamRequest | null = null;
  editNote = '';

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadRequests();
    this.loadCounts();
  }

  loadRequests() {
    this.isLoading = true;
    this.error = null;
    this.http.get<ExamRequest[]>(`${environment.apiUrl}/exam-assistance`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.requests = data || [];
        this.applyFilters();
        this.isLoading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les demandes d\'assistance.';
        this.isLoading = false;
      }
    });
  }

  loadCounts() {
    this.http.get<any>(`${environment.apiUrl}/exam-assistance/counts`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (c) => this.counts = c,
      error: () => {}
    });
  }

  applyFilters() {
    let list = [...this.requests];

    if (this.statusFilter !== 'all') {
      list = list.filter(r => r.status === this.statusFilter);
    }

    if (this.examTypeFilter !== 'all') {
      list = list.filter(r => r.examType === this.examTypeFilter);
    }

    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase().trim();
      list = list.filter(r =>
        r.fullName.toLowerCase().includes(term) ||
        r.email.toLowerCase().includes(term) ||
        r.examTitle.toLowerCase().includes(term) ||
        r.countryOfResidence.toLowerCase().includes(term)
      );
    }

    this.filteredRequests = list;
  }

  onFilterChange() { this.applyFilters(); }
  onSearchChange() { this.applyFilters(); }

  // ── Changement de statut ────────────────────────────────

  updateStatus(request: ExamRequest, newStatus: string) {
    this.http.patch<ExamRequest>(
      `${environment.apiUrl}/exam-assistance/${request.id}/status`,
      { status: newStatus },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: (updated) => {
        request.status = updated.status;
        request.updatedAt = updated.updatedAt;
        this.loadCounts();
        this.success = `Statut mis a jour: ${this.getStatusLabel(newStatus)}`;
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de la mise a jour du statut.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  // ── Note admin ──────────────────────────────────────────

  saveNote(request: ExamRequest) {
    this.http.patch<ExamRequest>(
      `${environment.apiUrl}/exam-assistance/${request.id}/note`,
      { adminNote: this.editNote },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: (updated) => {
        request.adminNote = updated.adminNote;
        this.success = 'Note enregistree.';
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de l\'enregistrement de la note.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  // ── Suppression ─────────────────────────────────────────

  deleteRequest(request: ExamRequest) {
    if (!confirm(`Supprimer la demande de ${request.fullName} ?`)) return;

    this.http.delete(`${environment.apiUrl}/exam-assistance/${request.id}`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: () => {
        this.requests = this.requests.filter(r => r.id !== request.id);
        this.applyFilters();
        this.loadCounts();
        this.success = 'Demande supprimee.';
        if (this.selectedRequest?.id === request.id) {
          this.closeDetail();
        }
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de la suppression.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  // ── Detail modal ────────────────────────────────────────

  openDetail(request: ExamRequest) {
    this.selectedRequest = request;
    this.editNote = request.adminNote || '';
    this.showDetailModal = true;
  }

  closeDetail() {
    this.showDetailModal = false;
    this.selectedRequest = null;
    this.editNote = '';
  }

  // ── Labels ──────────────────────────────────────────────

  getStatusLabel(status: string): string {
    switch (status) {
      case 'PENDING':     return 'En attente';
      case 'IN_PROGRESS': return 'En cours';
      case 'COMPLETED':   return 'Termine';
      case 'CANCELLED':   return 'Annule';
      default:            return status;
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':     return 'badge-pending';
      case 'IN_PROGRESS': return 'badge-progress';
      case 'COMPLETED':   return 'badge-completed';
      case 'CANCELLED':   return 'badge-cancelled';
      default:            return '';
    }
  }

  getExamTypeLabel(type: string): string {
    switch (type) {
      case 'TOLC':           return 'TOLC';
      case 'L2_ITALIAN':     return 'L2 / Italien';
      case 'IELTS_TOEFL':    return 'IELTS / TOEFL';
      case 'AGENT_FOLLOWUP': return 'Suivi Agent';
      default:               return type;
    }
  }

  getExamTypeClass(type: string): string {
    switch (type) {
      case 'TOLC':           return 'type-tolc';
      case 'L2_ITALIAN':     return 'type-l2';
      case 'IELTS_TOEFL':    return 'type-ielts';
      case 'AGENT_FOLLOWUP': return 'type-agent';
      default:               return '';
    }
  }

  goBack() { this.location.back(); }
}
