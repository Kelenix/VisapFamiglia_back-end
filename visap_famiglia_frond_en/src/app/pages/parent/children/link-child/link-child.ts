import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { ParentService, CreateParentLinkRequest } from '../../../../services/parent.service';
import { AuthService } from '../../../../services/auth.service';
import { ParentNavComponent } from '../../../../components/parent-nav/parent-nav';

@Component({
  selector: 'app-link-child',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, ParentNavComponent],
  template: `
    <div class="link-child">
      <app-parent-nav></app-parent-nav>
      
      <div class="link-container">
        <div class="link-header">
          <h1>Lier un Enfant</h1>
          <p>Créez un lien avec votre enfant en utilisant son email</p>
        </div>

        <div class="link-form-container">
          <form class="link-form" (ngSubmit)="submitLink()" #linkForm="ngForm">
            <div class="form-group">
              <label for="childEmail">Email de l'enfant *</label>
              <input
                type="email"
                id="childEmail"
                name="childEmail"
                [(ngModel)]="linkRequest.childEmail"
                #childEmail="ngModel"
                required
                email
                class="form-control"
                [class.error]="childEmail.invalid && childEmail.touched"
                placeholder="exemple@email.com"
              >
              <div class="error-message" *ngIf="childEmail.invalid && childEmail.touched">
                <span *ngIf="childEmail.errors?.['required']">L'email est obligatoire</span>
                <span *ngIf="childEmail.errors?.['email']">Format d'email invalide</span>
              </div>
            </div>

            <div class="form-group">
              <label for="relationship">Relation avec l'enfant *</label>
              <select
                id="relationship"
                name="relationship"
                [(ngModel)]="linkRequest.relationship"
                #relationship="ngModel"
                required
                class="form-control"
                [class.error]="relationship.invalid && relationship.touched"
              >
                <option value="">Sélectionnez une relation</option>
                <option value="PARENT">Parent</option>
                <option value="TUTOR">Tuteur légal</option>
                <option value="GUARDIAN">Tuteur</option>
                <option value="FAMILY_MEMBER">Membre de la famille</option>
              </select>
              <div class="error-message" *ngIf="relationship.invalid && relationship.touched">
                <span *ngIf="relationship.errors?.['required']">La relation est obligatoire</span>
              </div>
            </div>

            <div class="form-group">
              <label for="message">Message (optionnel)</label>
              <textarea
                id="message"
                name="message"
                [(ngModel)]="linkRequest.message"
                class="form-control"
                rows="4"
                placeholder="Ajoutez un message pour expliquer votre relation avec l'enfant..."
              ></textarea>
            </div>

            <div class="form-actions">
              <button
                type="button"
                class="btn-secondary"
                (click)="cancel()"
                [disabled]="isSubmitting"
              >
                Annuler
              </button>
              <button
                type="submit"
                class="btn-primary"
                [disabled]="linkForm.invalid || isSubmitting"
              >
                <i class="fas fa-spinner fa-spin" *ngIf="isSubmitting"></i>
                <span *ngIf="!isSubmitting">Créer le lien</span>
                <span *ngIf="isSubmitting">Création en cours...</span>
              </button>
            </div>
          </form>

          <!-- Informations importantes -->
          <div class="info-section">
            <h3>Informations importantes</h3>
            <div class="info-list">
              <div class="info-item">
                <i class="fas fa-info-circle"></i>
                <div>
                  <strong>Vérification requise</strong>
                  <p>Le lien sera créé en statut "En attente" et devra être vérifié par un agent.</p>
                </div>
              </div>
              <div class="info-item">
                <i class="fas fa-shield-alt"></i>
                <div>
                  <strong>Sécurité</strong>
                  <p>L'enfant recevra une notification et pourra accepter ou refuser le lien.</p>
                </div>
              </div>
              <div class="info-item">
                <i class="fas fa-clock"></i>
                <div>
                  <strong>Délai de traitement</strong>
                  <p>La vérification peut prendre jusqu'à 48 heures ouvrées.</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Success message -->
        <div class="success-message" *ngIf="successMessage">
          <i class="fas fa-check-circle"></i>
          <h3>Lien créé avec succès !</h3>
          <p>{{ successMessage }}</p>
          <button class="btn-primary" (click)="goToChildren()">
            Voir mes enfants
          </button>
        </div>

        <!-- Error message -->
        <div class="error-message" *ngIf="errorMessage">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur lors de la création</h3>
          <p>{{ errorMessage }}</p>
          <button class="btn-primary" (click)="retry()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./link-child.css']
})
export class LinkChildComponent implements OnInit {
  linkRequest = {
    childEmail: '',
    relationship: '',
    message: ''
  };

  isSubmitting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;

  constructor(
    private parentService: ParentService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    // Vérifier que l'utilisateur est un parent
    if (!this.authService.isParent()) {
      this.router.navigate(['/']);
      return;
    }
  }

  submitLink() {
    if (this.isSubmitting) return;

    this.isSubmitting = true;
    this.errorMessage = null;
    this.successMessage = null;

    console.log('=== DEBUG: Tentative de création de lien avec email:', this.linkRequest.childEmail);

    // Créer le lien via l'API en utilisant l'email de l'enfant
    this.parentService.createParentLinkByEmail(this.linkRequest.childEmail).subscribe({
      next: (link) => {
        console.log('=== DEBUG: Lien créé avec succès:', link);
        this.isSubmitting = false;
        this.successMessage = 'Le lien a été créé avec succès. Il sera vérifié par nos agents dans les plus brefs délais.';
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors de la création du lien:', error);
        this.isSubmitting = false;
        const errorMsg = error.error?.error || error.error?.message || error.message || 'Erreur lors de la création du lien';
        this.errorMessage = errorMsg;
      }
    });
  }

  cancel() {
    this.router.navigate(['/parent/children']);
  }

  retry() {
    this.errorMessage = null;
  }

  goToChildren() {
    this.router.navigate(['/parent/children']);
  }
}
