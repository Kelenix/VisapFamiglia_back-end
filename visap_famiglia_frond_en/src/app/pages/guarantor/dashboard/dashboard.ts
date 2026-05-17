import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { MessagingService } from '../../../services/messaging.service';
import { GuarantorNavComponent } from '../../../components/guarantor-nav/guarantor-nav';

interface AssignedStudent {
  assignmentId: number;
  studentId: number;
  studentFirstName: string;
  studentLastName: string;
  studentEmail: string;
  status: string;
  assignedAt: string;
}

@Component({
  selector: 'app-guarantor-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, GuarantorNavComponent],
  template: `
    <div class="guarantor-dashboard">
      <app-guarantor-nav></app-guarantor-nav>
      <div class="dashboard-container">

      <!-- Header — carte blanche identique aux autres pages -->
      <div class="page-header">
        <div class="page-header-content">
          <h1><i class="fas fa-shield-alt"></i> Tableau de Bord Garant</h1>
          <p>Bienvenue, <strong>{{ currentUser?.firstName }} {{ currentUser?.lastName }}</strong> — Gérez vos étudiants assignés</p>
        </div>
        <div class="page-header-actions">
          <button class="btn btn-secondary" (click)="loadDashboard()">
            <i class="fas fa-sync-alt"></i> Actualiser
          </button>
        </div>
      </div>

      <div class="dashboard-content" *ngIf="!isLoading">
        <!-- Statistiques -->
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-user-graduate"></i>
            </div>
            <div class="stat-content">
              <h3>{{ assignedStudents.length }}</h3>
              <p>Étudiants assignés</p>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-check-circle"></i>
            </div>
            <div class="stat-content">
              <h3>{{ acceptedCount }}</h3>
              <p>Assignations acceptées</p>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon">
              <i class="fas fa-clock"></i>
            </div>
            <div class="stat-content">
              <h3>{{ assignedCount }}</h3>
              <p>En attente</p>
            </div>
          </div>
        </div>

        <!-- Liste des étudiants assignés -->
        <div class="students-section">
          <h2>Mes Étudiants Assignés</h2>
          <div class="students-list" *ngIf="assignedStudents.length > 0; else noStudents">
            <div class="student-item" *ngFor="let student of assignedStudents">
              <div class="student-info">
                <div class="student-avatar">
                  <i class="fas fa-user"></i>
                </div>
                <div class="student-details">
                  <h3>{{ student.studentFirstName }} {{ student.studentLastName }}</h3>
                  <p class="student-email">{{ student.studentEmail }}</p>
                  <div class="student-meta">
                    <span class="status-badge" [ngClass]="getStatusClass(student.status)">
                      {{ getStatusText(student.status) }}
                    </span>
                    <span class="assigned-date" *ngIf="student.assignedAt">
                      Assigné le {{ formatDate(student.assignedAt) }}
                    </span>
                  </div>
                </div>
              </div>
              <div class="student-actions">
                <button class="btn-primary" (click)="startConversation(student)">
                  <i class="fas fa-comments"></i> Contacter
                </button>
              </div>
            </div>
          </div>
          
          <ng-template #noStudents>
            <div class="no-students">
              <i class="fas fa-user-graduate"></i>
              <h3>Aucun étudiant assigné</h3>
              <p>Vous n'avez pas encore d'étudiants assignés à votre compte.</p>
            </div>
          </ng-template>
        </div>
      </div>

      <!-- Loading state -->
      <div class="loading-state" *ngIf="isLoading">
        <div class="spinner"></div>
        <p>Chargement de votre tableau de bord...</p>
      </div>

      <!-- Error state -->
      <div class="error-state" *ngIf="error">
        <i class="fas fa-exclamation-triangle"></i>
        <h3>Erreur de chargement</h3>
        <p>{{ error }}</p>
        <button class="btn-primary" (click)="loadDashboard()">
          Réessayer
        </button>
      </div>
      </div>
    </div>
  `,
  styleUrls: ['./dashboard.css']
})
export class GuarantorDashboardComponent implements OnInit {
  assignedStudents: AssignedStudent[] = [];
  isLoading = true;
  error: string | null = null;
  currentUser: any = null;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private messagingService: MessagingService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadCurrentUser();
    this.loadDashboard();
  }

  loadCurrentUser() {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.currentUser = user;
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'utilisateur:', err);
      }
    });
  }

  loadDashboard() {
    this.isLoading = true;
    this.error = null;

    this.adminService.getMyAssignedStudents().subscribe({
      next: (students) => {
        console.log('Assigned students received:', students);
        this.assignedStudents = students || [];
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement du dashboard:', error);
        this.error = 'Impossible de charger votre tableau de bord. Veuillez réessayer.';
        this.isLoading = false;
      }
    });
  }

  get acceptedCount(): number {
    return this.assignedStudents.filter(s => s.status === 'ACCEPTED').length;
  }

  get assignedCount(): number {
    return this.assignedStudents.filter(s => s.status === 'ASSIGNED').length;
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'ACCEPTED': return 'status-accepted';
      case 'ASSIGNED': return 'status-assigned';
      case 'REJECTED': return 'status-rejected';
      case 'COMPLETED': return 'status-completed';
      default: return 'status-unknown';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'ACCEPTED': return 'Accepté';
      case 'ASSIGNED': return 'Assigné';
      case 'REJECTED': return 'Rejeté';
      case 'COMPLETED': return 'Terminé';
      default: return 'Inconnu';
    }
  }

  formatDate(dateString: string): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }

  startConversation(student: AssignedStudent) {
    // Vérifier si une conversation existe déjà avec cet étudiant
    this.messagingService.getUserConversations().subscribe({
      next: (conversations) => {
        const studentId = String(student.studentId);
        // Chercher une conversation existante avec cet étudiant
        const existing = conversations.find(
          c => c.otherParticipantId === studentId
        );
        if (existing) {
          // Conversation existante → aller directement à la discussion
          this.router.navigate(['/messaging', existing.id]);
        } else {
          // Aucune conversation → ouvrir le formulaire de nouvelle conversation
          this.router.navigate(['/messaging/new'], {
            queryParams: { studentId: student.studentId }
          });
        }
      },
      error: () => {
        // En cas d'erreur, ouvrir quand même le formulaire
        this.router.navigate(['/messaging/new'], {
          queryParams: { studentId: student.studentId }
        });
      }
    });
  }
}

