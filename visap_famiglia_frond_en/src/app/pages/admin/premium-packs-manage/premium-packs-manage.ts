import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

interface PackForm {
  name: string;
  price: number | null;
  currency: string;
  tierLabel: string;
  features: string;
  recommended: boolean;
  sortOrder: number;
  active: boolean;
  subscribeUrl: string;
  paymentInfo: string;
}

interface PackItem extends PackForm {
  id: string;
  createdAt: string;
  updatedAt: string | null;
}

@Component({
  selector: 'app-premium-packs-manage',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './premium-packs-manage.html',
  styleUrls: ['./premium-packs-manage.css']
})
export class PremiumPacksManageComponent implements OnInit {
  packs: PackItem[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  // Modal
  showModal = false;
  editingPack: PackItem | null = null;
  form: PackForm = this.emptyForm();

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadPacks();
  }

  loadPacks() {
    this.isLoading = true;
    this.error = null;
    this.http.get<PackItem[]>(`${environment.apiUrl}/premium-packs`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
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

  // ── CRUD ────────────────────────────────────────────────

  openCreateModal() {
    this.editingPack = null;
    this.form = this.emptyForm();
    this.showModal = true;
  }

  openEditModal(pack: PackItem) {
    this.editingPack = pack;
    this.form = {
      name: pack.name,
      price: pack.price,
      currency: pack.currency,
      tierLabel: pack.tierLabel,
      features: pack.features,
      recommended: pack.recommended,
      sortOrder: pack.sortOrder,
      active: pack.active,
      subscribeUrl: pack.subscribeUrl || '',
      paymentInfo: pack.paymentInfo || ''
    };
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.editingPack = null;
    this.form = this.emptyForm();
  }

  savePack() {
    if (!this.form.name || !this.form.price || !this.form.tierLabel || !this.form.features) return;

    const payload = { ...this.form };

    if (this.editingPack) {
      // Update
      this.http.put<PackItem>(
        `${environment.apiUrl}/premium-packs/${this.editingPack.id}`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Pack mis a jour.';
          this.closeModal();
          this.loadPacks();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la mise a jour.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    } else {
      // Create
      this.http.post<PackItem>(
        `${environment.apiUrl}/premium-packs`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Pack cree avec succes.';
          this.closeModal();
          this.loadPacks();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la creation.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    }
  }

  deletePack(pack: PackItem) {
    if (!confirm(`Supprimer le pack "${pack.name}" ?`)) return;

    this.http.delete(`${environment.apiUrl}/premium-packs/${pack.id}`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: () => {
        this.packs = this.packs.filter(p => p.id !== pack.id);
        this.success = 'Pack supprime.';
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de la suppression.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  toggleActive(pack: PackItem) {
    const newActive = !pack.active;
    this.http.put<any>(
      `${environment.apiUrl}/premium-packs/${pack.id}`,
      { active: newActive },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: () => {
        pack.active = newActive;
      },
      error: () => {
        this.error = 'Erreur lors du changement de statut.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  // ── Helpers ─────────────────────────────────────────────

  emptyForm(): PackForm {
    return {
      name: '',
      price: null,
      currency: 'FCFA',
      tierLabel: '',
      features: '',
      recommended: false,
      sortOrder: this.packs.length + 1,
      active: true,
      subscribeUrl: '',
      paymentInfo: 'Ou Orange Money au 690 082 792 - Yonkeu L. Fabrice'
    };
  }

  formatPrice(price: number | null): string {
    if (!price) return '0';
    return price.toLocaleString('fr-FR');
  }

  getFeaturesPreview(features: string): string {
    if (!features) return '';
    const lines = features.split('\n').filter(l => l.trim());
    return lines.length <= 2 ? lines.join(', ') : lines.slice(0, 2).join(', ') + '...';
  }

  isFormValid(): boolean {
    return !!this.form.name && !!this.form.price && !!this.form.tierLabel && !!this.form.features;
  }

  goBack() { this.location.back(); }
}
