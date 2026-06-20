import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { ParentService } from '../../../services/parent.service';
import { AuthService } from '../../../services/auth.service';
import { ParentNavComponent } from '../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-parent-children',
  standalone: true,
  imports: [CommonModule, RouterModule, ParentNavComponent],
  templateUrl: './children.html',
  styleUrls: ['./children.css']
})
export class ParentChildrenComponent implements OnInit {
  parentLinks: any[] = [];
  isLoading = true;
  error: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadLinks();
  }

  loadLinks() {
    this.isLoading = true;
    this.error = null;

    this.parentService.getMyParentLinks().subscribe({
      next: (links) => {
        this.parentLinks = links;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des liens:', error);
        this.error = 'Impossible de charger vos liens. Veuillez réessayer.';
        this.isLoading = false;
      }
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'status-verified';
      case 'PENDING': return 'status-pending';
      case 'REJECTED': return 'status-rejected';
      default: return 'status-unknown';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'VERIFIED': return 'Vérifié';
      case 'PENDING': return 'En attente de vérification';
      case 'REJECTED': return 'Rejeté';
      default: return 'Inconnu';
    }
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'Non spécifié';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }

  /**
   * Retourne le nom complet de l'enfant ou un identifiant par défaut
   */
  getChildName(link: any): string {
    if (link.child && link.child.firstName && link.child.lastName) {
      return `${link.child.firstName} ${link.child.lastName}`;
    }
    if (link.child && link.child.firstName) {
      return link.child.firstName;
    }
    if (link.child && link.child.email) {
      return link.child.email;
    }
    // Fallback si aucune information n'est disponible
    return `Enfant #${link.childId}`;
  }

  linkNewChild() {
    this.router.navigate(['/parent/children/link']);
  }

  viewChildDetails(childId: number) {
    this.router.navigate(['/parent/dossiers'], { queryParams: { childId } });
  }

  viewChildDossiers(childId: number) {
    this.router.navigate(['/parent/dossiers'], { queryParams: { childId } });
  }
}
