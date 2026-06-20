import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';

/**
 * Composant réutilisable de changement de mot de passe.
 * Affiche un formulaire (mot de passe actuel, nouveau, confirmation) et appelle
 * l'endpoint PUT /users/me/password. Peut être intégré dans n'importe quelle page profil.
 */
@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="change-password-section">
      <h2><i class="fas fa-key"></i> Modifier mon mot de passe</h2>

      <div *ngIf="success" class="cp-success">
        <i class="fas fa-check-circle"></i> {{ success }}
      </div>
      <div *ngIf="error" class="cp-error">
        <i class="fas fa-exclamation-triangle"></i> {{ error }}
      </div>

      <form (ngSubmit)="submit()" #pwdForm="ngForm" autocomplete="off">
        <div class="form-group">
          <label for="cp-current">Mot de passe actuel <span class="req">*</span></label>
          <input type="password" id="cp-current" name="currentPassword"
                 class="form-control"
                 [(ngModel)]="currentPassword" required
                 [disabled]="submitting"
                 autocomplete="current-password"
                 placeholder="Votre mot de passe actuel" />
        </div>

        <div class="form-group">
          <label for="cp-new">Nouveau mot de passe <span class="req">*</span></label>
          <input type="password" id="cp-new" name="newPassword"
                 class="form-control"
                 [(ngModel)]="newPassword" required minlength="8"
                 #newPwd="ngModel"
                 [disabled]="submitting"
                 autocomplete="new-password"
                 placeholder="Au moins 8 caractères" />
          <small class="cp-hint" *ngIf="newPwd.touched && newPwd.invalid">
            Le nouveau mot de passe doit contenir au moins 8 caractères.
          </small>
        </div>

        <div class="form-group">
          <label for="cp-confirm">Confirmer le nouveau mot de passe <span class="req">*</span></label>
          <input type="password" id="cp-confirm" name="confirmPassword"
                 class="form-control"
                 [(ngModel)]="confirmPassword" required
                 [disabled]="submitting"
                 autocomplete="new-password"
                 placeholder="Retapez le nouveau mot de passe" />
          <small class="cp-hint cp-mismatch" *ngIf="confirmPassword && newPassword !== confirmPassword">
            Les mots de passe ne correspondent pas.
          </small>
        </div>

        <button type="submit" class="btn btn-primary"
                [disabled]="submitting || pwdForm.invalid || newPassword !== confirmPassword">
          <i class="fas fa-spinner fa-spin" *ngIf="submitting"></i>
          <i class="fas fa-save" *ngIf="!submitting"></i>
          {{ submitting ? 'Modification…' : 'Changer le mot de passe' }}
        </button>
      </form>
    </div>
  `,
  styleUrls: ['./change-password.css']
})
export class ChangePasswordComponent {
  currentPassword = '';
  newPassword = '';
  confirmPassword = '';
  submitting = false;
  error: string | null = null;
  success: string | null = null;

  constructor(private authService: AuthService) {}

  submit() {
    if (this.submitting) return;
    this.error = null;
    this.success = null;

    if (!this.currentPassword || !this.newPassword) {
      this.error = 'Veuillez remplir tous les champs.';
      return;
    }
    if (this.newPassword !== this.confirmPassword) {
      this.error = 'Les mots de passe ne correspondent pas.';
      return;
    }
    if (this.newPassword.length < 8) {
      this.error = 'Le nouveau mot de passe doit contenir au moins 8 caractères.';
      return;
    }

    this.submitting = true;
    this.authService.changePassword(this.currentPassword, this.newPassword).subscribe({
      next: (res) => {
        this.submitting = false;
        this.success = res?.message || 'Votre mot de passe a été modifié avec succès.';
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmPassword = '';
        setTimeout(() => this.success = null, 6000);
      },
      error: (err) => {
        this.submitting = false;
        this.error = err?.error?.error || err?.error?.message || 'Erreur lors de la modification du mot de passe.';
      }
    });
  }
}
