import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { AuthService } from '../../../services/auth.service';

export interface UserInfo {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  roles: string[];
  preferredLocale: string | null;
  premiumActive: boolean;
  emailVerified: boolean;
}

@Component({
  selector: 'app-all-users',
  templateUrl: './all-users.html',
  styleUrls: ['./all-users.css'],
  imports: [CommonModule, FormsModule, RouterModule],
  standalone: true
})
export class AllUsersComponent implements OnInit {
  users: UserInfo[] = [];
  filteredUsers: UserInfo[] = [];
  isLoading = false;
  error: string | null = null;

  searchTerm = '';
  roleFilter = 'all';

  // Stats
  stats = { total: 0, students: 0, agents: 0, parents: 0, guarantors: 0, admins: 0 };

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private location: Location
  ) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.isLoading = true;
    this.error = null;
    this.http.get<UserInfo[]>(`${environment.apiUrl}/users`, {
      headers: this.authService.getAuthHeaders()
    }).subscribe({
      next: (data) => {
        this.users = data || [];
        this.computeStats();
        this.applyFilters();
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur chargement utilisateurs:', err);
        this.error = 'Impossible de charger les utilisateurs.';
        this.isLoading = false;
      }
    });
  }

  computeStats() {
    this.stats.total = this.users.length;
    this.stats.students = this.users.filter(u => this.hasRole(u, 'ROLE_ETUDIANT')).length;
    this.stats.agents = this.users.filter(u => this.hasRole(u, 'ROLE_AGENT')).length;
    this.stats.parents = this.users.filter(u => this.hasRole(u, 'ROLE_PARENT')).length;
    this.stats.guarantors = this.users.filter(u => this.hasRole(u, 'ROLE_GARANT')).length;
    this.stats.admins = this.users.filter(u => this.hasRole(u, 'ROLE_ADMIN')).length;
  }

  applyFilters() {
    let list = [...this.users];

    // Role filter
    if (this.roleFilter !== 'all') {
      list = list.filter(u => this.hasRole(u, this.roleFilter));
    }

    // Search
    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase().trim();
      list = list.filter(u =>
        (u.firstName || '').toLowerCase().includes(term) ||
        (u.lastName || '').toLowerCase().includes(term) ||
        (u.email || '').toLowerCase().includes(term)
      );
    }

    this.filteredUsers = list;
  }

  onSearchChange() { this.applyFilters(); }
  onRoleFilterChange() { this.applyFilters(); }

  hasRole(user: UserInfo, role: string): boolean {
    return user.roles && user.roles.includes(role);
  }

  getRoleBadges(user: UserInfo): { label: string; cls: string }[] {
    if (!user.roles) return [];
    const map: Record<string, { label: string; cls: string }> = {
      'ROLE_ETUDIANT': { label: 'Etudiant', cls: 'badge-student' },
      'ROLE_AGENT': { label: 'Agent', cls: 'badge-agent' },
      'ROLE_PARENT': { label: 'Parent', cls: 'badge-parent' },
      'ROLE_GARANT': { label: 'Garant', cls: 'badge-guarantor' },
      'ROLE_ADMIN': { label: 'Admin', cls: 'badge-admin' },
      'ROLE_STRUCTURE': { label: 'Structure', cls: 'badge-structure' }
    };
    return user.roles.map(r => map[r] || { label: r.replace('ROLE_', ''), cls: 'badge-other' });
  }

  getVerifiedClass(user: UserInfo): string {
    return user.emailVerified ? 'verified-yes' : 'verified-no';
  }

  getVerifiedText(user: UserInfo): string {
    return user.emailVerified ? 'Verifie' : 'Non verifie';
  }

  goBack() { this.location.back(); }
}
