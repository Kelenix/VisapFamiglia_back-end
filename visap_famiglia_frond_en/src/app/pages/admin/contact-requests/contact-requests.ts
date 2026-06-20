import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

export interface ContactRequestInfo {
  id: string;
  subject: string;
  message: string;
  preferredContactType: string;
  status: string;
  createdAt: string;
  requesterName: string;
  requesterEmail: string;
  requesterId: string;
  dossierId: string;
  dossierNumber: string;
  assignedAgentId?: string;
  assignedAgentName?: string;
  assignedAt?: string;
  resolvedAt?: string;
}

export interface AgentOption {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
}

@Component({
  selector: 'app-contact-requests',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './contact-requests.html',
  styleUrls: ['./contact-requests.css']
})
export class ContactRequestsComponent implements OnInit {
  requests: ContactRequestInfo[] = [];
  filteredRequests: ContactRequestInfo[] = [];
  agents: AgentOption[] = [];
  isLoading = false;
  error: string | null = null;

  // Filtres
  statusFilter = 'all';
  searchTerm = '';

  // Compteurs
  counts = { pending: 0, assigned: 0, resolved: 0, total: 0 };

  // Assignation
  assigningId: string | null = null;
  selectedAgentId: { [requestId: string]: string } = {};

  // Détail modal
  showDetailModal = false;
  selectedRequest: ContactRequestInfo | null = null;

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadRequests();
    this.loadAgents();
    this.loadCounts();
  }

  loadRequests() {
    this.isLoading = true;
    this.error = null;
    this.http.get<ContactRequestInfo[]>(`${environment.apiUrl}/contact-requests`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.requests = data || [];
        this.applyFilters();
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur chargement demandes:', err);
        this.error = 'Impossible de charger les demandes de contact.';
        this.isLoading = false;
      }
    });
  }

  loadAgents() {
    this.http.get<any[]>(`${environment.apiUrl}/users`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (users) => {
        this.agents = (users || []).filter(u =>
          u.roles && u.roles.includes('ROLE_AGENT')
        ).map(u => ({
          id: u.id,
          firstName: u.firstName || '',
          lastName: u.lastName || '',
          email: u.email
        }));
      },
      error: (err) => console.error('Erreur chargement agents:', err)
    });
  }

  loadCounts() {
    this.http.get<any>(`${environment.apiUrl}/contact-requests/counts`, {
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

    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase().trim();
      list = list.filter(r =>
        r.requesterName.toLowerCase().includes(term) ||
        r.requesterEmail.toLowerCase().includes(term) ||
        r.subject.toLowerCase().includes(term) ||
        r.dossierNumber.toLowerCase().includes(term)
      );
    }

    this.filteredRequests = list;
  }

  onStatusFilterChange() { this.applyFilters(); }
  onSearchChange() { this.applyFilters(); }

  assignAgent(request: ContactRequestInfo) {
    const agentId = this.selectedAgentId[request.id];
    if (!agentId) return;

    this.assigningId = request.id;
    this.http.patch<any>(`${environment.apiUrl}/contact-requests/${request.id}/assign`,
      { agentId },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: (res) => {
        request.status = 'ASSIGNED';
        request.assignedAgentName = res.agentName;
        request.assignedAgentId = agentId;
        this.assigningId = null;
        this.loadCounts();
      },
      error: (err) => {
        console.error('Erreur assignation:', err);
        this.assigningId = null;
      }
    });
  }

  openDetail(request: ContactRequestInfo) {
    this.selectedRequest = request;
    this.showDetailModal = true;
  }

  closeDetail() {
    this.showDetailModal = false;
    this.selectedRequest = null;
  }

  getStatusLabel(status: string): string {
    switch (status) {
      case 'PENDING':  return 'En attente';
      case 'ASSIGNED': return 'Assignée';
      case 'RESOLVED': return 'Résolue';
      default:         return status;
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':  return 'badge-pending';
      case 'ASSIGNED': return 'badge-assigned';
      case 'RESOLVED': return 'badge-resolved';
      default:         return 'badge-other';
    }
  }

  getContactLabel(type: string): string {
    switch (type) {
      case 'EMAIL':  return 'Email';
      case 'PHONE':  return 'Téléphone';
      case 'CHAT':   return 'Chat';
      case 'TICKET': return 'Ticket';
      default:       return type;
    }
  }

  goBack() { this.location.back(); }
}
