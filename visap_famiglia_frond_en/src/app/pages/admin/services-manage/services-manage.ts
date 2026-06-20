import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

interface ServiceForm {
  title: string;
  description: string;
  iconClass: string;
  iconColor: string;
  sortOrder: number;
  active: boolean;
}

interface ServiceItem extends ServiceForm {
  id: string;
  createdAt: string | null;
}

/** Icones FontAwesome courantes pour les services */
const ICON_OPTIONS = [
  { value: 'fas fa-graduation-cap', label: 'Graduation' },
  { value: 'fas fa-plane', label: 'Avion' },
  { value: 'fas fa-dollar-sign', label: 'Dollar' },
  { value: 'fas fa-home', label: 'Maison' },
  { value: 'fas fa-comments', label: 'Commentaires' },
  { value: 'fas fa-user-tie', label: 'Agent' },
  { value: 'fas fa-book', label: 'Livre' },
  { value: 'fas fa-globe', label: 'Globe' },
  { value: 'fas fa-handshake', label: 'Poignee de main' },
  { value: 'fas fa-shield-alt', label: 'Bouclier' },
  { value: 'fas fa-heart', label: 'Coeur' },
  { value: 'fas fa-star', label: 'Etoile' },
  { value: 'fas fa-file-alt', label: 'Document' },
  { value: 'fas fa-briefcase', label: 'Valise' },
  { value: 'fas fa-university', label: 'Universite' },
  { value: 'fas fa-phone', label: 'Telephone' },
  { value: 'fas fa-envelope', label: 'Email' },
  { value: 'fas fa-clock', label: 'Horloge' }
];

@Component({
  selector: 'app-services-manage',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './services-manage.html',
  styleUrls: ['./services-manage.css']
})
export class ServicesManageComponent implements OnInit {
  services: ServiceItem[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  // Modal
  showModal = false;
  editingItem: ServiceItem | null = null;
  form: ServiceForm = this.emptyForm();

  iconOptions = ICON_OPTIONS;

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadServices();
  }

  loadServices() {
    this.isLoading = true;
    this.error = null;
    this.http.get<ServiceItem[]>(`${environment.apiUrl}/site-services`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.services = data || [];
        this.isLoading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les services.';
        this.isLoading = false;
      }
    });
  }

  // ── CRUD ────────────────────────────────────────────────

  openCreateModal() {
    this.editingItem = null;
    this.form = this.emptyForm();
    this.showModal = true;
  }

  openEditModal(item: ServiceItem) {
    this.editingItem = item;
    this.form = {
      title: item.title,
      description: item.description,
      iconClass: item.iconClass,
      iconColor: item.iconColor,
      sortOrder: item.sortOrder,
      active: item.active
    };
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.editingItem = null;
    this.form = this.emptyForm();
  }

  saveService() {
    if (!this.form.title || !this.form.description || !this.form.iconClass) return;

    const payload = { ...this.form };

    if (this.editingItem) {
      this.http.put<ServiceItem>(
        `${environment.apiUrl}/site-services/${this.editingItem.id}`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Service mis a jour.';
          this.closeModal();
          this.loadServices();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la mise a jour.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    } else {
      this.http.post<ServiceItem>(
        `${environment.apiUrl}/site-services`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Service cree avec succes.';
          this.closeModal();
          this.loadServices();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la creation.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    }
  }

  deleteService(item: ServiceItem) {
    if (!confirm(`Supprimer le service "${item.title}" ?`)) return;

    this.http.delete(`${environment.apiUrl}/site-services/${item.id}`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: () => {
        this.services = this.services.filter(s => s.id !== item.id);
        this.success = 'Service supprime.';
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de la suppression.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  toggleActive(item: ServiceItem) {
    const newActive = !item.active;
    this.http.put<any>(
      `${environment.apiUrl}/site-services/${item.id}`,
      { active: newActive },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: () => {
        item.active = newActive;
      },
      error: () => {
        this.error = 'Erreur lors du changement de statut.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  // ── Helpers ─────────────────────────────────────────────

  emptyForm(): ServiceForm {
    return {
      title: '',
      description: '',
      iconClass: 'fas fa-star',
      iconColor: 'green',
      sortOrder: this.services ? this.services.length + 1 : 1,
      active: true
    };
  }

  getIconLabel(iconClass: string): string {
    const found = ICON_OPTIONS.find(o => o.value === iconClass);
    return found ? found.label : iconClass;
  }

  isFormValid(): boolean {
    return !!this.form.title && !!this.form.description && !!this.form.iconClass;
  }

  goBack() { this.location.back(); }
}
