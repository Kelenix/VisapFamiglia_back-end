import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-not-found',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="not-found-page">
      <div class="not-found-container">
        <div class="error-code">404</div>
        <h1 class="error-title">Page introuvable</h1>
        <p class="error-message">
          La page que vous recherchez n'existe pas ou a été déplacée.
        </p>
        <div class="error-actions">
          <a routerLink="/" class="btn-home">
            <i class="fas fa-home"></i>
            Retour à l'accueil
          </a>
          <button class="btn-back" (click)="goBack()">
            <i class="fas fa-arrow-left"></i>
            Page précédente
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .not-found-page {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #1A472A 0%, #2D5A3D 100%);
      padding: 2rem;
    }
    .not-found-container {
      text-align: center;
      color: white;
      max-width: 500px;
    }
    .error-code {
      font-size: 8rem;
      font-weight: 900;
      line-height: 1;
      color: rgba(255,255,255,0.15);
      text-shadow: 0 4px 20px rgba(0,0,0,0.3);
    }
    .error-title {
      font-size: 2rem;
      font-weight: 700;
      margin: 1rem 0;
    }
    .error-message {
      font-size: 1.1rem;
      opacity: 0.85;
      margin-bottom: 2.5rem;
      line-height: 1.6;
    }
    .error-actions {
      display: flex;
      gap: 1rem;
      justify-content: center;
      flex-wrap: wrap;
    }
    .btn-home, .btn-back {
      padding: 0.85rem 1.75rem;
      border-radius: 8px;
      font-weight: 600;
      font-size: 1rem;
      cursor: pointer;
      transition: all 0.2s ease;
      display: flex;
      align-items: center;
      gap: 0.5rem;
      text-decoration: none;
    }
    .btn-home {
      background: #28a745;
      color: white;
      border: none;
    }
    .btn-home:hover { background: #218838; transform: translateY(-2px); }
    .btn-back {
      background: transparent;
      color: white;
      border: 2px solid rgba(255,255,255,0.4);
    }
    .btn-back:hover { border-color: white; transform: translateY(-2px); }
  `]
})
export class NotFoundComponent {
  goBack() {
    window.history.back();
  }
}
