import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { DialogService } from '../../../services/dialog.service';

interface ArchivedDossier {
  id: string; dossierNumber: string; status: string; visaCountry: string; archivedAt: string;
  owner: { id: string; email: string; firstName: string; lastName: string; } | null;
}

@Component({
  selector: 'app-admin-archived',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './archived.html',
  styleUrl: './archived.css'
})
export class AdminArchivedComponent implements OnInit {
  dossiers: ArchivedDossier[] = [];
  isLoading = true;
  success: string | null = null;
  error: string | null = null;

  constructor(private http: HttpClient, private dialogService: DialogService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.isLoading = true;
    this.http.get<ArchivedDossier[]>(`${environment.apiUrl}/admin/dossiers/archived`).subscribe({
      next: (d) => { this.dossiers = d; this.isLoading = false; },
      error: () => { this.error = 'Impossible de charger les dossiers archivés.'; this.isLoading = false; }
    });
  }

  async restore(id: string) {
    const result = await this.dialogService.showConfirm({
      title: 'Restaurer le dossier',
      message: 'Ce dossier sera retiré des archives et redeviendra accessible normalement.',
      confirmText: 'Restaurer',
      cancelText: 'Annuler',
      type: 'info'
    });
    if (!result.confirmed) return;
    this.http.post(`${environment.apiUrl}/admin/dossiers/${id}/restore`, {}).subscribe({
      next: () => { this.success = 'Dossier restauré avec succès.'; setTimeout(() => this.success = null, 3000); this.load(); },
      error: (e) => { this.error = e?.error?.message || 'Erreur lors de la restauration.'; }
    });
  }

  formatDate(d: string): string { if (!d) return '-'; return new Date(d).toLocaleDateString('fr-FR', { day:'2-digit', month:'2-digit', year:'numeric', hour:'2-digit', minute:'2-digit' }); }
}
