import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { HeaderComponent } from '../../components/header/header';
import { FooterComponent } from '../../components/footer/footer';

export interface PremiumPack {
  id: string;
  name: string;
  price: number;
  currency: string;
  tierLabel: string;
  features: string;
  recommended: boolean;
  sortOrder: number;
  subscribeUrl: string | null;
  paymentInfo: string | null;
}

@Component({
  selector: 'app-visa-premium',
  standalone: true,
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './visa-premium.html',
  styleUrl: './visa-premium.css'
})
export class VisaPremiumComponent implements OnInit {
  packs: PremiumPack[] = [];
  isLoading = true;
  error = '';

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.loadPacks();
  }

  loadPacks() {
    this.isLoading = true;
    this.http.get<PremiumPack[]>(`${environment.apiUrl}/premium-packs/public`)
      .subscribe({
        next: (data) => {
          this.packs = data || [];
          this.isLoading = false;
        },
        error: () => {
          this.error = 'Impossible de charger les packs.';
          this.isLoading = false;
        }
      });
  }

  getFeaturesList(pack: PremiumPack): string[] {
    if (!pack.features) return [];
    return pack.features.split('\n').filter(f => f.trim() !== '');
  }

  formatPrice(price: number): string {
    return price.toLocaleString('fr-FR');
  }

  onSubscribe(pack: PremiumPack) {
    if (pack.subscribeUrl) {
      window.open(pack.subscribeUrl, '_blank');
    }
  }
}
