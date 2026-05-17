import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AdminService, StudentInfo } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-student-details',
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './student-details.html',
  styleUrls: ['./student-details.css']
})
export class StudentDetailsComponent implements OnInit {
  student: StudentInfo | null = null;
  studentProfile: any = null;   // données complètes du profil étudiant
  isLoading = true;
  error: string | null = null;
  success: string | null = null;

  // Mode édition
  isEditing = false;
  isSaving = false;
  editData: any = {};

  // Messagerie
  isGeneratingCode = false;
  messagingCode: string | null = null;
  existingMessagingCode: string | null = null;
  existingCodeUsed = false;
  existingCodeCreatedAt: string | null = null;
  codeModalVisible = false;
  codeMessage: string | null = null;
  copySuccess = false;

  // Suppression
  showDeleteConfirm = false;
  isDeleting = false;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private http: HttpClient
  ) {}

  ngOnInit() {
    this.route.params.subscribe(params => {
      const userId = params['id'];
      if (userId) {
        this.loadStudentDetails(userId);
      }
    });
  }

  loadStudentDetails(userId: string) {
    this.isLoading = true;
    this.error = null;

    // Chargement direct depuis l'endpoint détail (plus rapide, pas de dépendance à la liste)
    const headers = this.authService.getAuthHeaders();
    this.http.get<any>(`${environment.apiUrl}/student/onboarding/admin/students/${userId}`, { headers }).subscribe({
      next: (profile) => {
        this.studentProfile = profile;

        // Construire l'objet StudentInfo à partir des données du profil complet
        this.student = {
          userId:                  profile.userId,
          firstName:               profile.firstName || '',
          lastName:                profile.lastName  || '',
          email:                   profile.email     || '',
          status:                  'ACTIVE',
          createdAt:               profile.createdAt || '',
          phone:                   profile.phone     || null,
          stepDescription:         profile.stepDescription,
          b2CertificateType:       profile.b2CertificateType,
          b2CertificateScore:      profile.b2CertificateScore,
          b2CertificateFilename:   profile.b2CertificateFilename,
          b2CertificateProvided:   profile.b2CertificateProvided  || false,
          b2CertificateValidated:  profile.b2CertificateValidated || false,
          submittedAt:             profile.submittedAt,
          messagingActivated:      profile.messagingActivated     || false,
          deleted:                 profile.deleted                || false,
        };

        this.isLoading = false;

        // Charger le code messagerie en arrière-plan
        this.adminService.getExistingMessagingCode(userId).subscribe({
          next: (res) => {
            if (res.hasCode && res.activationCode) {
              this.existingMessagingCode  = res.activationCode;
              this.existingCodeUsed       = res.used ?? false;
              this.existingCodeCreatedAt  = res.createdAt ?? null;
            }
          },
          error: () => {}
        });
      },
      error: () => {
        // Étudiant introuvable ou supprimé — retour au tableau de bord admin
        this.isLoading = false;
        this.router.navigate(['/admin']);
      }
    });
  }

  // loadFullProfile intégré dans loadStudentDetails — méthode conservée vide pour ne pas casser les références

  // ── CRUD ───────────────────────────────────────────────

  startEdit() {
    this.editData = {
      firstName: this.student?.firstName || '',
      lastName:  this.student?.lastName  || '',
      email:     this.student?.email     || '',
    };
    this.isEditing = true;
    this.success = null;
    this.error = null;
  }

  cancelEdit() {
    this.isEditing = false;
    this.editData = {};
  }

  saveEdit() {
    if (!this.student) return;
    this.isSaving = true;
    const headers = this.authService.getAuthHeaders();
    this.http.patch<any>(
      `${environment.apiUrl}/users/me`,
      this.editData,
      { headers }
    ).subscribe({
      next: () => {
        // Recharger les données
        this.loadStudentDetails(this.student!.userId);
        this.isEditing = false;
        this.isSaving = false;
        this.success = 'Informations mises à jour avec succès.';
        setTimeout(() => this.success = null, 4000);
      },
      error: (err) => {
        this.isSaving = false;
        this.error = err.error?.message || 'Erreur lors de la mise à jour.';
      }
    });
  }

  confirmDelete() {
    // Si le compte est déjà supprimé (soft delete par l'étudiant), on supprime directement sans confirmation
    if (this.student?.deleted) {
      this.deleteStudent();
    } else {
      this.showDeleteConfirm = true;
    }
  }

  cancelDelete() { this.showDeleteConfirm = false; }

  deleteStudent() {
    if (!this.student) return;
    this.isDeleting = true;
    const headers = this.authService.getAuthHeaders();
    this.http.delete<any>(
      `${environment.apiUrl}/admin/students/${this.student.userId}`,
      { headers }
    ).subscribe({
      next: () => {
        // Retour au tableau de bord après suppression
        this.router.navigate(['/admin']);
      },
      error: (err) => {
        this.isDeleting = false;
        this.showDeleteConfirm = false;
        this.error = err.error?.message || 'Erreur lors de la suppression.';
      }
    });
  }

  // ── Messagerie ─────────────────────────────────────────

  generateMessagingCode() {
    if (!this.student) return;
    this.isGeneratingCode = true;
    this.codeMessage = null;
    this.messagingCode = null;

    this.adminService.generateMessagingActivationCode(this.student.userId).subscribe({
      next: (response) => {
        this.isGeneratingCode = false;
        if (response.success && response.activationCode) {
          this.messagingCode = response.activationCode;
          this.codeMessage = null;
        } else {
          this.codeMessage = response.message || 'Messagerie déjà activée.';
        }
        this.codeModalVisible = true;
      },
      error: (err) => {
        this.isGeneratingCode = false;
        const msg = err.error?.message || err.message || '';
        this.codeMessage = msg.toLowerCase().includes('déjà')
          ? 'La messagerie est déjà activée pour cet étudiant.'
          : msg || 'Erreur lors de la génération du code.';
        this.codeModalVisible = true;
      }
    });
  }

  copyCode(codeOverride?: string) {
    const code = codeOverride || this.messagingCode || this.existingMessagingCode;
    if (!code) return;
    navigator.clipboard.writeText(code).then(() => {
      this.copySuccess = true;
      setTimeout(() => this.copySuccess = false, 3000);
    }).catch(() => {
      const t = document.createElement('textarea');
      t.value = code;
      document.body.appendChild(t);
      t.select();
      document.execCommand('copy');
      document.body.removeChild(t);
      this.copySuccess = true;
      setTimeout(() => this.copySuccess = false, 3000);
    });
  }

  closeCodeModal() {
    this.codeModalVisible = false;
    this.messagingCode = null;
    this.codeMessage = null;
    this.copySuccess = false;
  }

  // ── Helpers ────────────────────────────────────────────

  validateStudent() {
    if (this.student) this.router.navigate(['/admin/validation', this.student.userId]);
  }

  viewCertificate() {
    if (!this.student?.b2CertificateFilename) { this.error = 'Aucun fichier disponible'; return; }
    this.adminService.downloadB2Certificate(this.student.userId).subscribe({
      next: (blob: Blob) => {
        const url = window.URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => window.URL.revokeObjectURL(url), 100);
      },
      error: () => { this.error = 'Erreur lors de l\'ouverture du certificat'; }
    });
  }

  getStatusClass(): string {
    if (this.student?.deleted)               return 'status-deleted';
    if (this.student?.b2CertificateValidated) return 'status-completed';
    if (this.student?.b2CertificateProvided)  return 'status-pending';
    return 'status-blocked';
  }

  getStatusText(): string {
    if (this.student?.deleted)               return 'Supprimé';
    if (this.student?.b2CertificateValidated) return 'Validé';
    if (this.student?.b2CertificateProvided)  return 'En attente';
    return 'Bloqué';
  }

  getDisplayFilename(filename: string | undefined): string {
    if (!filename) return 'Aucun fichier';
    return filename.includes('|') ? filename.split('|')[0] : filename;
  }

  formatDate(dateStr: string | undefined): string {
    if (!dateStr) return '—';
    try { return new Date(dateStr).toLocaleDateString('fr-FR', { day:'2-digit', month:'2-digit', year:'numeric', hour:'2-digit', minute:'2-digit' }); }
    catch { return dateStr; }
  }

  goBack() { this.router.navigate(['/admin']); }
}
