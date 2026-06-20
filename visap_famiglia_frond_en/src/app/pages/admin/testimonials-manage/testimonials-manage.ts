import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

interface TestimonialForm {
  authorName: string;
  authorRole: string;
  text: string;
  sortOrder: number;
  active: boolean;
}

interface TestimonialItem extends TestimonialForm {
  id: string;
  createdAt: string | null;
}

@Component({
  selector: 'app-testimonials-manage',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './testimonials-manage.html',
  styleUrls: ['./testimonials-manage.css']
})
export class TestimonialsManageComponent implements OnInit {
  testimonials: TestimonialItem[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;

  // Modal
  showModal = false;
  editingItem: TestimonialItem | null = null;
  form: TestimonialForm = this.emptyForm();

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadTestimonials();
  }

  loadTestimonials() {
    this.isLoading = true;
    this.error = null;
    this.http.get<TestimonialItem[]>(`${environment.apiUrl}/testimonials`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.testimonials = data || [];
        this.isLoading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les temoignages.';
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

  openEditModal(item: TestimonialItem) {
    this.editingItem = item;
    this.form = {
      authorName: item.authorName,
      authorRole: item.authorRole,
      text: item.text,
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

  saveTestimonial() {
    if (!this.form.authorName || !this.form.authorRole || !this.form.text) return;

    const payload = { ...this.form };

    if (this.editingItem) {
      this.http.put<TestimonialItem>(
        `${environment.apiUrl}/testimonials/${this.editingItem.id}`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Temoignage mis a jour.';
          this.closeModal();
          this.loadTestimonials();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la mise a jour.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    } else {
      this.http.post<TestimonialItem>(
        `${environment.apiUrl}/testimonials`,
        payload,
        { headers: this.authService.getAuthHeaders() }
      ).subscribe({
        next: () => {
          this.success = 'Temoignage cree avec succes.';
          this.closeModal();
          this.loadTestimonials();
          setTimeout(() => this.success = null, 3000);
        },
        error: () => {
          this.error = 'Erreur lors de la creation.';
          setTimeout(() => this.error = null, 5000);
        }
      });
    }
  }

  deleteTestimonial(item: TestimonialItem) {
    if (!confirm(`Supprimer le temoignage de "${item.authorName}" ?`)) return;

    this.http.delete(`${environment.apiUrl}/testimonials/${item.id}`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: () => {
        this.testimonials = this.testimonials.filter(t => t.id !== item.id);
        this.success = 'Temoignage supprime.';
        setTimeout(() => this.success = null, 3000);
      },
      error: () => {
        this.error = 'Erreur lors de la suppression.';
        setTimeout(() => this.error = null, 5000);
      }
    });
  }

  toggleActive(item: TestimonialItem) {
    const newActive = !item.active;
    this.http.put<any>(
      `${environment.apiUrl}/testimonials/${item.id}`,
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

  emptyForm(): TestimonialForm {
    return {
      authorName: '',
      authorRole: '',
      text: '',
      sortOrder: this.testimonials ? this.testimonials.length + 1 : 1,
      active: true
    };
  }

  getTextPreview(text: string): string {
    if (!text) return '';
    return text.length > 80 ? text.substring(0, 80) + '...' : text;
  }

  isFormValid(): boolean {
    return !!this.form.authorName && !!this.form.authorRole && !!this.form.text;
  }

  goBack() { this.location.back(); }
}
