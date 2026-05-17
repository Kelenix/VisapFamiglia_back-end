import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { DialogService, DialogConfig } from '../../services/dialog.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-custom-dialog',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="dialog-overlay" *ngIf="visible" (click)="onOverlayClick()">
      <div class="dialog-container" (click)="$event.stopPropagation()">

        <!-- Bande colorée en haut -->
        <div class="dialog-stripe" [ngClass]="'stripe-' + config.type"></div>

        <div class="dialog-inner">
          <!-- Icône UNE seule fois dans un cercle coloré -->
          <div class="dialog-icon-wrap" [ngClass]="'icon-' + config.type" *ngIf="config.showIcon">
            <i [class]="getIconClass()"></i>
          </div>

          <h3 class="dialog-title">{{ config.title }}</h3>
          <p class="dialog-message" [innerHTML]="getFormattedMessage()"></p>

          <div class="dialog-footer">
            <button
              *ngIf="config.cancelText"
              type="button"
              class="btn btn-cancel"
              (click)="onCancel()"
              [disabled]="loading">
              {{ config.cancelText }}
            </button>
            <button
              type="button"
              class="btn btn-confirm"
              [ngClass]="'btn-' + config.type"
              (click)="onConfirm()"
              [disabled]="loading">
              <i class="fas fa-spinner fa-spin" *ngIf="loading"></i>
              <i [class]="getIconClass()" *ngIf="!loading"></i>
              <span>{{ loading ? 'Chargement…' : config.confirmText }}</span>
            </button>
          </div>
        </div>

      </div>
    </div>
  `,
  styleUrls: ['./custom-dialog.component.css']
})
export class CustomDialogComponent implements OnInit, OnDestroy {
  visible = false;
  config: DialogConfig = {
    title: 'Confirmation',
    message: 'Êtes-vous sûr de vouloir continuer ?',
    confirmText: 'Confirmer',
    cancelText: 'Annuler',
    type: 'warning',
    showIcon: true
  };
  loading = false;
  
  private subscription?: Subscription;

  constructor(private dialogService: DialogService, private sanitizer: DomSanitizer) {}

  ngOnInit() {
    this.subscription = this.dialogService.getDialogState().subscribe(state => {
      this.visible = state.visible;
      this.config = state.config;
      this.loading = state.loading;
      
      // Empêcher le scroll du body quand le dialogue est ouvert
      if (this.visible) {
        document.body.style.overflow = 'hidden';
      } else {
        document.body.style.overflow = 'auto';
      }
    });
  }

  ngOnDestroy() {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
    // Restaurer le scroll du body
    document.body.style.overflow = 'auto';
  }

  onConfirm() {
    this.dialogService.confirm();
  }

  onCancel() {
    this.dialogService.cancel();
  }

  onOverlayClick() {
    this.dialogService.hide();
  }

  getFormattedMessage(): SafeHtml {
    // 1. Échapper tous les caractères HTML du message (contenu non fiable)
    const escaped = this.config.message
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#x27;');
    // 2. Ajouter <br> pour les sauts de ligne (généré par nous, pas par l'utilisateur)
    const withBreaks = escaped.replace(/\n/g, '<br>');
    // 3. bypassSecurityTrustHtml est sûr ici : tout le contenu utilisateur a été échappé
    return this.sanitizer.bypassSecurityTrustHtml(withBreaks);
  }

  getIconClass(): string {
    switch (this.config.type) {
      case 'warning':
        return 'fas fa-exclamation-triangle';
      case 'info':
        return 'fas fa-info-circle';
      case 'success':
        return 'fas fa-check-circle';
      case 'danger':
        return 'fas fa-times-circle';
      default:
        return 'fas fa-question-circle';
    }
  }

  getConfirmButtonClass(): string {
    switch (this.config.type) {
      case 'warning':
        return 'btn-warning';
      case 'info':
        return 'btn-info';
      case 'success':
        return 'btn-success';
      case 'danger':
        return 'btn-danger';
      default:
        return 'btn-primary';
    }
  }
}
