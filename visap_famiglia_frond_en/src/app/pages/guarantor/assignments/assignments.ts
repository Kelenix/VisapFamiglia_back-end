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
  templateUrl: './assignments.html',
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

