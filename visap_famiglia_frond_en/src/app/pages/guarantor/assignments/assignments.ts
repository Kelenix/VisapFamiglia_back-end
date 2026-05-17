import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { GuarantorService } from '../../../services/guarantor.service';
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
  selector: 'app-guarantor-assignments',
  standalone: true,
  imports: [CommonModule, RouterModule, GuarantorNavComponent],
  template: `
    <div class="guarantor-assignments">
      <app-guarantor-nav></app-guarantor-nav>
      <div class="assignments-container">
        <!-- Header — carte blanche identique aux autres pages -->
        <div class="page-header">
          <div class="page-header-content">
            <h1><i class="fas fa-list-alt"></i> Mes Engagements</h1>
            <p>Gérez vos engagements de garantie et suivez les étudiants pour lesquels vous vous êtes porté garant</p>
          </div>
          <div class="page-header-actions">
            <button class="btn btn-secondary" (click)="loadAssignments()">
              <i class="fas fa-sync-alt"></i> Actualiser
            </button>
          </div>
        </div>

        <div class="assignments-content" *ngIf="!isLoading">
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

          <!-- Liste des engagements -->
          <div class="assignments-section">
            <h2>Mes Engagements</h2>
            <div class="assignments-list" *ngIf="assignedStudents.length > 0; else noAssignments">
              <div class="assignment-item" *ngFor="let student of assignedStudents">
                <div class="assignment-info">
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
                <div class="assignment-actions">
                  <button class="btn-primary" (click)="startConversation(student)">
                    <i class="fas fa-comments"></i> Contacter
                  </button>
                  <button 
                    class="btn-accept" 
                    *ngIf="student.status === 'ASSIGNED'"
                    (click)="updateStatus(student, 'ACCEPTED')">
                    <i class="fas fa-check"></i> Accepter
                  </button>
                  <button 
                    class="btn-reject" 
                    *ngIf="student.status === 'ASSIGNED'"
                    (click)="updateStatus(student, 'REJECTED')">
                    <i class="fas fa-times"></i> Refuser
                  </button>
                </div>
              </div>
            </div>
            
            <ng-template #noAssignments>
              <div class="no-assignments">
                <i class="fas fa-user-graduate"></i>
                <h3>Aucun engagement</h3>
                <p>Vous n'avez pas encore d'engagements de garantie.</p>
              </div>
            </ng-template>
          </div>
        </div>

        <!-- Loading state -->
        <div class="loading-state" *ngIf="isLoading">
          <div class="spinner"></div>
          <p>Chargement de vos engagements...</p>
        </div>

        <!-- Error state -->
        <div class="error-state" *ngIf="error">
          <i class="fas fa-exclamation-triangle"></i>
          <h3>Erreur de chargement</h3>
          <p>{{ error }}</p>
          <button class="btn-primary" (click)="loadAssignments()">
            Réessayer
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./assignments.css']
})
export class GuarantorAssignmentsComponent implements OnInit {
  assignedStudents: AssignedStudent[] = [];
  isLoading = true;
  error: string | null = null;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private guarantorService: GuarantorService,
    private messagingService: MessagingService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadAssignments();
  }

  loadAssignments() {
    this.isLoading = true;
    this.error = null;

    this.adminService.getMyAssignedStudents().subscribe({
      next: (students) => {
        console.log('Assigned students received:', students);
        this.assignedStudents = students || [];
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des engagements:', error);
        this.error = 'Impossible de charger vos engagements. Veuillez réessayer.';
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
    this.messagingService.getUserConversations().subscribe({
      next: (conversations) => {
        const studentId = String(student.studentId);
        const existing = conversations.find(c => c.otherParticipantId === studentId);
        if (existing) {
          this.router.navigate(['/messaging', existing.id]);
        } else {
          this.router.navigate(['/messaging/new'], {
            queryParams: { studentId: student.studentId }
          });
        }
      },
      error: () => {
        this.router.navigate(['/messaging/new'], {
          queryParams: { studentId: student.studentId }
        });
      }
    });
  }

  updateStatus(student: AssignedStudent, status: string) {
    if (!student.assignmentId) {
      this.error = 'ID d\'assignation manquant';
      return;
    }

    this.guarantorService.updateAssignmentStatus(student.assignmentId, status).subscribe({
      next: () => {
        // Recharger les données après mise à jour
        this.loadAssignments();
      },
      error: (err) => {
        console.error('Erreur lors de la mise à jour du statut:', err);
        this.error = err.error?.message || 'Erreur lors de la mise à jour du statut. Veuillez réessayer.';
        setTimeout(() => {
          this.error = null;
        }, 5000);
      }
    });
  }
}

