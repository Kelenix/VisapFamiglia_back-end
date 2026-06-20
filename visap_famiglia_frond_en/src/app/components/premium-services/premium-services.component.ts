import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PremiumService, PremiumServiceData } from '../../services/premium.service';

@Component({
  selector: 'app-premium-services',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="premium-services-container">
      <div class="premium-header">
        <h2>Pourquoi choisir VisApp Premium ?</h2>
        <p>Obtenez une assistance personnalisée et des services exclusifs pour maximiser vos chances de succès.</p>
        
        <div class="premium-features">
          <div class="feature-item">
            <i class="fas fa-shield-alt"></i>
            <span>Paiement sécurisé</span>
          </div>
          <div class="feature-item">
            <i class="fas fa-clock"></i>
            <span>Activation sous 24h</span>
          </div>
          <div class="feature-item">
            <i class="fas fa-headset"></i>
            <span>Support dédié</span>
          </div>
        </div>
      </div>

      <div class="services-grid">
        <div 
          *ngFor="let service of services" 
          class="service-card"
          [class.popular]="service.popular"
          [class]="'service-' + service.color">
          
          <div class="service-header">
            <div class="service-icon" [class]="'icon-' + service.color">
              <i [class]="getIconClass(service.icon)"></i>
            </div>
            <div class="service-badge" *ngIf="service.popular">
              <span>★ Populaire</span>
            </div>
          </div>

          <div class="service-content">
            <h3 class="service-title">{{ service.name }}</h3>
            <p class="service-description">{{ service.description }}</p>
            
            <div class="service-price">
              <span class="price">{{ service.price }}</span>
            </div>

            <div class="service-features">
              <ul>
                <li *ngFor="let feature of service.features">
                  <i class="fas fa-check"></i>
                  {{ feature }}
                </li>
              </ul>
            </div>
          </div>

          <div class="service-footer">
            <button 
              class="btn-choose"
              [class]="'btn-' + service.color"
              (click)="selectService(service.id)"
              [disabled]="isLoading">
              <i class="fas fa-spinner fa-spin" *ngIf="isLoading"></i>
              <span *ngIf="!isLoading">Choisir ce pack</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./premium-services.component.css']
})
export class PremiumServicesComponent implements OnInit {
  services: PremiumServiceData[] = [];
  isLoading = false;

  constructor(private premiumService: PremiumService) {}

  ngOnInit() {
    this.loadServices();
  }

  loadServices() {
    this.services = this.premiumService.getAllServices();
  }

  selectService(serviceId: string) {
    this.isLoading = true;
    
    // Simulation d'un délai pour l'UX
    setTimeout(() => {
      this.premiumService.redirectToPayment(serviceId);
      this.isLoading = false;
    }, 500);
  }

  getIconClass(icon: string): string {
    const iconMap: { [key: string]: string } = {
      'star': 'fas fa-star',
      'shield': 'fas fa-shield-alt',
      'crown': 'fas fa-crown',
      'diamond': 'fas fa-gem',
      'trophy': 'fas fa-trophy'
    };
    return iconMap[icon] || 'fas fa-star';
  }
}
