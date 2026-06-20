import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { ParentService } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-dossiers',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ParentNavComponent],
  templateUrl: './dossiers.html',
  styleUrls: ['./dossiers.css']
})
export class ParentDossiersComponent implements OnInit {
  dossiers: any[] = [];
  filteredDossiers: any[] = [];
  children: any[] = [];
  selectedChild = '';
  statusFilter = '';
  isLoading = true;
  error: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadDossiers();
  }

  loadDossiers() {
    this.isLoading = true;
    this.error = null;

    // Charger les enfants VERIFIED avec leurs dossiers
    this.parentService.getChildrenWithDossiers().subscribe({
      next: (children) => {
        // Les enfants retournés sont déjà filtrés par VERIFIED côté backend
        this.children = children.map((child: any) => ({
          id: child.id,
          firstName: child.firstName || '',
          lastName: child.lastName || ''
        }));

        // Construire la liste des dossiers avec les noms des enfants
        this.dossiers = [];
        children.forEach((child: any) => {
          if (child.dossiers && Array.isArray(child.dossiers)) {
            child.dossiers.forEach((dossier: any) => {
              this.dossiers.push({
                ...dossier,
                childId: child.id,
                childName: `${child.firstName || ''} ${child.lastName || ''}`.trim() || child.email || 'Enfant'
              });
            });
          }
        });
        
        this.filteredDossiers = [...this.dossiers];
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des dossiers:', error);
        if (error.status === 403) {
          this.error = 'Accès refusé. Vérifiez que votre compte parent est bien activé.';
        } else if (error.status === 404) {
          this.error = 'Aucun profil parent trouvé. Contactez l\'administrateur.';
        } else if (error.status === 0) {
          this.error = 'Serveur inaccessible. Vérifiez que le backend est démarré sur le port 8087.';
        } else {
          this.error = `Impossible de charger les dossiers (${error.status || 'erreur réseau'}). Veuillez réessayer.`;
        }
        this.isLoading = false;
      }
    });
  }

  filterDossiers() {
    this.filteredDossiers = this.dossiers.filter(dossier => {
      const childMatch = !this.selectedChild || dossier.childId.toString() === this.selectedChild.toString();
      const statusMatch = !this.statusFilter || dossier.status === this.statusFilter;
      return childMatch && statusMatch;
    });
  }

  getStatusClass(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'status-approved';
      case 'rejected': return 'status-rejected';
      case 'in_review': return 'status-review';
      case 'submitted': return 'status-submitted';
      case 'draft': return 'status-draft';
      default: return 'status-unknown';
    }
  }

  getStatusText(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'Approuvé';
      case 'rejected': return 'Rejeté';
      case 'in_review': return 'En révision';
      case 'submitted': return 'Soumis';
      case 'draft': return 'Brouillon';
      default: return 'Inconnu';
    }
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  viewDossierDetails(dossierId: string) {
    this.router.navigate(['/parent/dossiers', dossierId]);
  }

  viewDossierDocuments(dossierId: string) {
    this.router.navigate(['/parent/dossiers', dossierId, 'documents']);
  }
}
