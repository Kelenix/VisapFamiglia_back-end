import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

export interface ParentLinkAdmin {
  id: string;
  parent: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
  };
  child: {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
  };
  status: 'PENDING' | 'VERIFIED' | 'REJECTED';
  verifiedAt?: string;
}

@Component({
  selector: 'app-admin-parent-links',
  templateUrl: './parent-links.html',
  styleUrls: ['./parent-links.css'],
  imports: [CommonModule, FormsModule, RouterModule],
  standalone: true
})
export class AdminParentLinksComponent implements OnInit {
  parentLinks: ParentLinkAdmin[] = [];
  filteredLinks: ParentLinkAdmin[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  // Filtres
  statusFilter: 'ALL' | 'PENDING' | 'VERIFIED' | 'REJECTED' = 'ALL';

  constructor(
    private adminService: AdminService,
    public router: Router,
    private dialogService: DialogService,
    private messageService: MessageService,
    private http: HttpClient,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.loadParentLinks();
  }

  /**
   * Charge toutes les relations Parent-Enfant
   */
  loadParentLinks() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    const url = `${environment.apiUrl}/admin/parent-links`;
    console.log('=== DEBUG: Chargement des relations Parent-Enfant depuis:', url);
    
    this.http.get<ParentLinkAdmin[]>(url, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (links) => {
        console.log('=== DEBUG: Réponse reçue - Nombre de relations:', links?.length || 0);
        console.log('=== DEBUG: Données complètes:', JSON.stringify(links, null, 2));
        
        if (links && Array.isArray(links)) {
          this.parentLinks = links;
          this.applyFilters();
          console.log('=== DEBUG: Relations filtrées:', this.filteredLinks.length);
        } else {
          console.warn('=== DEBUG: Réponse invalide - pas un tableau:', links);
          this.parentLinks = [];
          this.filteredLinks = [];
        }
        this.isLoading = false;
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur complète:', error);
        console.error('=== DEBUG: Status:', error.status);
        console.error('=== DEBUG: Message:', error.message);
        console.error('=== DEBUG: Error body:', error.error);
        this.error = `Impossible de charger les relations Parent-Enfant. ${error.error?.message || error.message || 'Erreur inconnue'}`;
        this.isLoading = false;
      }
    });
  }

  /**
   * Applique les filtres
   */
  applyFilters() {
    this.filteredLinks = this.parentLinks.filter(link => {
      if (this.statusFilter === 'ALL') {
        return true;
      }
      return link.status === this.statusFilter;
    });
  }

  /**
   * Approuve une relation
   */
  approveLink(link: ParentLinkAdmin) {
    this.dialogService.showConfirm({
      title: 'Approuver la relation',
      message: 'Êtes-vous sûr de vouloir approuver cette relation ?',
      confirmText: 'Approuver',
      cancelText: 'Annuler',
      type: 'warning'
    }).then(result => {
      if (result.confirmed) {
        const url = `${environment.apiUrl}/parent-links/${link.id}/verify?approve=true`;
        this.http.post<any>(url, {}, {
          headers: this.authService.getAuthHeaders()
        }).subscribe({
          next: () => {
            // Recharger la liste complète pour avoir les données à jour
            this.loadParentLinks();
            this.success = 'Relation approuvée avec succès.';
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            console.error('Erreur lors de l\'approbation:', error);
            this.error = 'Impossible d\'approuver la relation. Veuillez réessayer.';
            setTimeout(() => this.error = null, 5000);
          }
        });
      }
    });
  }

  /**
   * Rejette une relation
   */
  rejectLink(link: ParentLinkAdmin) {
    this.dialogService.showConfirm({
      title: 'Rejeter la relation',
      message: 'Êtes-vous sûr de vouloir rejeter cette relation ?',
      confirmText: 'Rejeter',
      cancelText: 'Annuler',
      type: 'danger'
    }).then(result => {
      if (result.confirmed) {
        const url = `${environment.apiUrl}/parent-links/${link.id}/verify?approve=false`;
        this.http.post<any>(url, {}, {
          headers: this.authService.getAuthHeaders()
        }).subscribe({
          next: () => {
            // Recharger la liste complète pour avoir les données à jour
            this.loadParentLinks();
            this.success = 'Relation rejetée avec succès.';
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            console.error('Erreur lors du rejet:', error);
            this.error = 'Impossible de rejeter la relation. Veuillez réessayer.';
            setTimeout(() => this.error = null, 5000);
          }
        });
      }
    });
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(status: string): string {
    switch (status) {
      case 'PENDING': return 'En attente';
      case 'VERIFIED': return 'Approuvé';
      case 'REJECTED': return 'Rejeté';
      default: return 'Inconnu';
    }
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING': return 'status-pending';
      case 'VERIFIED': return 'status-verified';
      case 'REJECTED': return 'status-rejected';
      default: return 'status-unknown';
    }
  }

  /**
   * Formate une date
   */
  formatDate(dateString?: string): string {
    if (!dateString) return 'Non spécifié';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  /**
   * Retourne le nom complet de l'enfant
   */
  getChildFullName(link: ParentLinkAdmin): string {
    const child = link.child;
    if (child.firstName && child.lastName) {
      return `${child.firstName} ${child.lastName}`;
    }
    return child.email;
  }

  /**
   * Retourne le nom complet du parent
   */
  getParentFullName(link: ParentLinkAdmin): string {
    const parent = link.parent;
    if (parent.firstName && parent.lastName) {
      return `${parent.firstName} ${parent.lastName}`;
    }
    return parent.email;
  }

  getInitials(firstName?: string, lastName?: string): string {
    const f = firstName?.charAt(0).toUpperCase() || '';
    const l = lastName?.charAt(0).toUpperCase() || '';
    return f + l || '?';
  }

  countByStatus(status: string): number {
    return this.parentLinks.filter(l => l.status === status).length;
  }
}

