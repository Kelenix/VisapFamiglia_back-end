import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';

export interface AdminInfo {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  createdAt: string;
  updatedAt: string;
  roles: string[];
  emailVerified?: boolean;
}

@Component({
  selector: 'app-admin-admins',
  templateUrl: './admins.html',
  styleUrls: ['./admins.css'],
  imports: [CommonModule, FormsModule, RouterModule],
  standalone: true
})
export class AdminAdminsComponent implements OnInit {
  admins: AdminInfo[] = [];
  filteredAdmins: AdminInfo[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  searchTerm: string = '';

  // Statistiques
  stats = {
    total: 0,
    verified: 0,
    unverified: 0
  };

  constructor(
    private adminService: AdminService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadAdmins();
  }

  /**
   * Charge tous les administrateurs
   */
  loadAdmins() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.adminService.getAllAdmins().subscribe({
      next: (admins) => {
        this.admins = admins.map(admin => ({
          id: admin.id,
          email: admin.email,
          firstName: admin.firstName,
          lastName: admin.lastName,
          createdAt: admin.createdAt,
          updatedAt: admin.updatedAt,
          roles: admin.roles || [],
          emailVerified: admin.emailVerified
        }));
        this.filteredAdmins = this.admins;
        this.updateStats();
        this.isLoading = false;
        console.log('=== DEBUG: Administrateurs chargés:', this.admins);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des administrateurs: ' + (error.error?.message || error.message);
        console.error('=== DEBUG: Erreur chargement administrateurs:', error);
      }
    });
  }

  /**
   * Met à jour les statistiques
   */
  updateStats() {
    this.stats.total = this.admins.length;
    this.stats.verified = this.admins.filter(admin => admin.emailVerified).length;
    this.stats.unverified = this.admins.filter(admin => !admin.emailVerified).length;
  }

  /**
   * Filtre les administrateurs selon le terme de recherche
   */
  filterAdmins() {
    if (!this.searchTerm.trim()) {
      this.filteredAdmins = this.admins;
      return;
    }

    const term = this.searchTerm.toLowerCase();
    this.filteredAdmins = this.admins.filter(admin =>
      admin.firstName.toLowerCase().includes(term) ||
      admin.lastName.toLowerCase().includes(term) ||
      admin.email.toLowerCase().includes(term)
    );
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(admin: AdminInfo): string {
    return admin.emailVerified ? 'status-verified' : 'status-unverified';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(admin: AdminInfo): string {
    return admin.emailVerified ? 'Vérifié' : 'Non vérifié';
  }

  /**
   * Retourne à la page précédente
   */
  goBack() {
    this.location.back();
  }
}

