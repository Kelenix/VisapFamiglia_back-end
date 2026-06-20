import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { AdminService, StudentInfo } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-students',
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './students.html',
  styleUrls: ['./students.css']
})
export class StudentsComponent implements OnInit {
  students: StudentInfo[] = [];
  filteredStudents: StudentInfo[] = [];
  isLoading = true;
  error: string | null = null;
  searchTerm = '';
  statusFilter = 'all';

  // Modal de code d'activation
  showCodeModal = false;
  generatedCode = '';
  selectedStudent: StudentInfo | null = null;
  copySuccess = false;
  isGeneratingCode = false;
  codeError: string | null = null;       // ← erreur séparée pour ne pas cacher la liste
  codeInfoMessage: string | null = null; // ← info (messagerie déjà activée)

  // Toggle premium
  togglingPremiumId: string | null = null;

  constructor(
    private http: HttpClient,
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit() {
    if (!this.adminService.isAdmin()) {
      this.error = 'Accès refusé. Rôle administrateur requis.';
      return;
    }
    this.loadStudents();
  }

  loadStudents() {
    this.isLoading = true;
    this.error = null;

    this.adminService.getAllStudents().subscribe({
      next: (students: StudentInfo[]) => {
        this.students = students;
        this.filteredStudents = students;
        this.isLoading = false;
      },
      error: (error: any) => {
        this.error = 'Erreur lors du chargement des étudiants';
        this.isLoading = false;
        console.error('Erreur:', error);
      }
    });
  }

  onSearchChange() {
    this.applyFilters();
  }

  onStatusFilterChange() {
    this.applyFilters();
  }

  applyFilters() {
    let filtered = [...this.students];

    // Filter by search term
    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(student =>
        student.firstName.toLowerCase().includes(term) ||
        student.lastName.toLowerCase().includes(term) ||
        student.email.toLowerCase().includes(term)
      );
    }

    // Filtre par statut
    if (this.statusFilter !== 'all') {
      filtered = filtered.filter(student => {
        switch (this.statusFilter) {
          case 'deleted':   return student.deleted === true;
          case 'completed': return !student.deleted && student.b2CertificateValidated;
          case 'pending':   return !student.deleted && student.b2CertificateProvided && !student.b2CertificateValidated;
          case 'blocked':   return !student.deleted && !student.b2CertificateProvided;
          default:          return true;
        }
      });
    }

    this.filteredStudents = filtered;
  }

  getStatusClass(student: StudentInfo): string {
    if (student.deleted)               return 'status-deleted';
    if (student.b2CertificateValidated) return 'status-completed';
    if (student.b2CertificateProvided)  return 'status-pending';
    return 'status-blocked';
  }

  getStatusText(student: StudentInfo): string {
    if (student.deleted)               return 'Supprimé';
    if (student.b2CertificateValidated) return 'Validé';
    if (student.b2CertificateProvided)  return 'En attente';
    return 'Bloqué';
  }

  viewStudentDetails(student: StudentInfo) {
    // Navigate to student details page
    this.router.navigate(['/admin/student-details', student.userId]);
  }

  /**
   * Génère un code d'activation pour la messagerie d'un étudiant
   */
  generateMessagingCode(student: StudentInfo) {
    this.selectedStudent = student;
    this.isGeneratingCode = true;
    this.codeError = null;
    this.codeInfoMessage = null;

    this.adminService.generateMessagingActivationCode(student.userId).subscribe({
      next: (response) => {
        this.isGeneratingCode = false;
        if (response.success && response.activationCode) {
          this.generatedCode = response.activationCode;
          this.showCodeModal = true;
          this.copySuccess = false;
        } else {
          // Messagerie déjà activée → afficher dans le modal info, pas comme erreur principale
          this.codeInfoMessage = response.message || 'Messagerie déjà activée';
          this.showCodeModal = true;
        }
      },
      error: (error) => {
        this.isGeneratingCode = false;
        const msg = error.error?.message || error.message || '';
        if (msg.toLowerCase().includes('déjà activée') || msg.toLowerCase().includes('already')) {
          // Afficher dans le modal, pas comme erreur principale
          this.codeInfoMessage = 'La messagerie est déjà activée pour cet étudiant.';
          this.showCodeModal = true;
        } else {
          this.codeError = msg || 'Erreur lors de la génération du code.';
          this.showCodeModal = true;
        }
      }
    });
  }

  /**
   * Ferme le modal de code
   */
  closeCodeModal() {
    this.showCodeModal = false;
    this.generatedCode = '';
    this.selectedStudent = null;
    this.copySuccess = false;
    this.codeError = null;
    this.codeInfoMessage = null;
  }

  /**
   * Copie le code dans le presse-papiers
   */
  copyCode() {
    if (this.generatedCode) {
      navigator.clipboard.writeText(this.generatedCode).then(() => {
        this.copySuccess = true;
        setTimeout(() => {
          this.copySuccess = false;
        }, 3000);
      }).catch(() => {
        // Fallback pour les navigateurs qui ne supportent pas clipboard API
        const textArea = document.createElement('textarea');
        textArea.value = this.generatedCode;
        document.body.appendChild(textArea);
        textArea.select();
        document.execCommand('copy');
        document.body.removeChild(textArea);
        this.copySuccess = true;
        setTimeout(() => {
          this.copySuccess = false;
        }, 3000);
      });
    }
  }

  /**
   * Active/désactive le statut premium d'un étudiant
   */
  togglePremium(student: StudentInfo) {
    const newStatus = !student.premiumActive;
    this.togglingPremiumId = student.userId;

    this.http.patch<any>(`${environment.apiUrl}/users/${student.userId}/premium`,
      { premiumActive: newStatus },
      { headers: this.authService.getAuthHeaders() }
    ).subscribe({
      next: () => {
        student.premiumActive = newStatus;
        this.togglingPremiumId = null;
      },
      error: (err) => {
        console.error('Erreur changement premium:', err);
        this.togglingPremiumId = null;
      }
    });
  }

  goBack() {
    this.location.back();
  }
}
