import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DossierService, DossierHistoryEntry } from '../../services/dossier.service';

@Component({
  selector: 'app-dossier-timeline',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dossier-timeline.html',
  styleUrl:    './dossier-timeline.css'
})
export class DossierTimelineComponent implements OnInit {
  @Input() dossierId!: string;

  history: DossierHistoryEntry[] = [];
  isLoading = true;
  error: string | null = null;

  constructor(private dossierService: DossierService) {}

  ngOnInit() {
    if (!this.dossierId) return;
    this.dossierService.getDossierHistory(this.dossierId).subscribe({
      next:  (h) => { this.history = h; this.isLoading = false; },
      error: ()  => { this.error = 'Impossible de charger l\'historique.'; this.isLoading = false; }
    });
  }

  statusLabel(status: string | null): string {
    if (!status) return 'Création';
    const labels: Record<string, string> = {
      DRAFT:      'Brouillon',
      SUBMITTED:  'Soumis',
      IN_REVIEW:  'En révision',
      APPROVED:   'Approuvé',
      REJECTED:   'Rejeté',
      PENDING:    'En attente'
    };
    return labels[status] ?? status;
  }

  statusClass(status: string | null): string {
    if (!status) return 'status-draft';
    const map: Record<string, string> = {
      DRAFT:     'status-draft',
      SUBMITTED: 'status-submitted',
      IN_REVIEW: 'status-review',
      APPROVED:  'status-approved',
      REJECTED:  'status-rejected',
      PENDING:   'status-pending'
    };
    return map[status] ?? 'status-draft';
  }

  statusIcon(status: string | null): string {
    if (!status) return 'fas fa-plus-circle';
    const map: Record<string, string> = {
      DRAFT:     'fas fa-edit',
      SUBMITTED: 'fas fa-paper-plane',
      IN_REVIEW: 'fas fa-search',
      APPROVED:  'fas fa-check-circle',
      REJECTED:  'fas fa-times-circle',
      PENDING:   'fas fa-clock'
    };
    return map[status] ?? 'fas fa-circle';
  }
}
