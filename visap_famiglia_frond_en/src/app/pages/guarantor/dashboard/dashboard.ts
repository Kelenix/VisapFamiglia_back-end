import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { GuarantorService, AssignedStudent } from '../../../services/guarantor.service';
import { AuthService } from '../../../services/auth.service';
import { MessagingService } from '../../../services/messaging.service';
import { GuarantorNavComponent } from '../../../components/guarantor-nav/guarantor-nav';

@Component({
  selector: 'app-guarantor-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, GuarantorNavComponent],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class GuarantorDashboardComponent implements OnInit {
  assignedStudents: AssignedStudent[] = [];
  isLoading = true;
  error: string | null = null;
  currentUser: any = null;

  constructor(
    private guarantorService: GuarantorService,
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

    this.guarantorService.getMyAssignedStudents().subscribe({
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
        const studentId = student.studentId;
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

