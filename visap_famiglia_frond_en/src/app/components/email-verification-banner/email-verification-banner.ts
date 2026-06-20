import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { AuthService, UserDto } from '../../services/auth.service';

/**
 * Bandeau persistant affiché sur toutes les pages quand l'utilisateur connecté
 * a une adresse email non vérifiée (`emailVerified === false`).
 *
 * <p>Comportement :
 * - Masqué si pas connecté ou si emailVerified est null/undefined/true
 * - Bouton "Renvoyer l'email" avec feedback inline
 * - Bouton fermer (dismiss session uniquement, réapparaît au reload)</p>
 */
@Component({
  selector: 'app-email-verification-banner',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div *ngIf="visible" class="email-verif-banner" role="status">
      <div class="banner-content">
        <i class="fas fa-envelope-open-text"></i>
        <div class="banner-text">
          <strong>Vérifiez votre adresse email.</strong>
          Cliquez sur le lien envoyé à <span class="email">{{ user?.email }}</span>
          pour finaliser l'activation de votre compte.
        </div>
        <div class="banner-actions">
          <button type="button" class="btn-resend" (click)="resend()" [disabled]="resending">
            <i *ngIf="resending" class="fas fa-spinner fa-spin"></i>
            {{ resending ? 'Envoi…' : 'Renvoyer l\\'email' }}
          </button>
          <button type="button" class="btn-dismiss" (click)="dismiss()" aria-label="Masquer">
            <i class="fas fa-times"></i>
          </button>
        </div>
      </div>
      <div *ngIf="feedback" class="banner-feedback">{{ feedback }}</div>
    </div>
  `,
  styles: [`
    .email-verif-banner {
      position: sticky; top: 0; z-index: 1000;
      background: #fffbeb;
      border-bottom: 2px solid #fbbf24;
      color: #78350f;
      padding: 10px 16px;
      font-size: 14px;
      box-shadow: 0 2px 4px rgba(0,0,0,.05);
    }
    .banner-content {
      display: flex; align-items: center; gap: 12px;
      max-width: 1200px; margin: 0 auto;
    }
    .banner-content > i {
      font-size: 20px; color: #d97706; flex-shrink: 0;
    }
    .banner-text { flex: 1; line-height: 1.4; }
    .banner-text .email { font-weight: 600; }
    .banner-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
    .btn-resend {
      background: #d97706; color: #fff;
      border: none; border-radius: 6px;
      padding: 6px 14px; font-size: 13px; font-weight: 600;
      cursor: pointer; transition: background .2s;
    }
    .btn-resend:hover:not(:disabled) { background: #b45309; }
    .btn-resend:disabled { opacity: .6; cursor: not-allowed; }
    .btn-dismiss {
      background: transparent; border: none;
      color: #92400e; cursor: pointer;
      padding: 4px 8px; font-size: 16px;
    }
    .btn-dismiss:hover { color: #78350f; }
    .banner-feedback {
      max-width: 1200px; margin: 6px auto 0;
      font-size: 13px; color: #1e40af;
      text-align: center;
    }
    @media (max-width: 640px) {
      .banner-content { flex-wrap: wrap; }
      .banner-text { flex-basis: 100%; order: 2; }
      .banner-actions { order: 1; margin-left: auto; }
    }
  `]
})
export class EmailVerificationBannerComponent implements OnInit, OnDestroy {
  user: UserDto | null = null;
  dismissed = false;
  resending = false;
  feedback: string | null = null;

  private sub: Subscription | null = null;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.sub = this.authService.currentUser$.subscribe(user => {
      this.user = user;
      // Si on change d'utilisateur, on réinitialise le dismiss
      if (!user) { this.dismissed = false; this.feedback = null; }
    });
  }

  ngOnDestroy() {
    this.sub?.unsubscribe();
  }

  get visible(): boolean {
    if (this.dismissed) return false;
    if (!this.user) return false;
    // Seul `false` explicite déclenche le bandeau — pour ne pas embêter les comptes pré-existants
    return this.user.emailVerified === false;
  }

  dismiss() {
    this.dismissed = true;
  }

  resend() {
    if (!this.user?.email || this.resending) return;
    this.resending = true;
    this.feedback = null;
    this.authService.resendVerification(this.user.email).subscribe({
      next: (res) => {
        this.resending = false;
        this.feedback = res?.message || 'Email envoyé. Pensez à vérifier vos spams.';
      },
      error: () => {
        this.resending = false;
        // Même message qu'en succès (anti-énumération)
        this.feedback = 'Email envoyé. Pensez à vérifier vos spams.';
      }
    });
  }
}
