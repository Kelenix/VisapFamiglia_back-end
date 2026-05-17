import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AdminService, StudentInfo } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-validation',
  imports: [CommonModule, FormsModule],
  templateUrl: './validation.html',
  styleUrls: ['./validation.css']
})
export class ValidationComponent implements OnInit {
  student: StudentInfo | null = null;
  isLoading = true;
  error: string | null = null;
  validationNotes = '';
  isSubmitting = false;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit() {
    if (!this.adminService.isAdmin()) {
      this.error = 'Accès refusé. Rôle administrateur requis.';
      return;
    }
    
    const userId = this.route.snapshot.paramMap.get('userId');
    console.log('=== DEBUG: ValidationComponent - userId from route:', userId);
    if (userId) {
      this.loadStudentDetails(userId);
    } else {
      this.error = 'ID étudiant manquant';
      console.error('=== DEBUG: ValidationComponent - userId is null or undefined');
    }
  }

  loadStudentDetails(userId: string) {
    this.isLoading = true;
    this.error = null;

    console.log('=== DEBUG: ValidationComponent.loadStudentDetails ===');
    console.log('userId parameter:', userId);
    console.log('====================================================');

    this.adminService.getStudentDetails(userId).subscribe({
      next: (student: StudentInfo) => {
        console.log('=== DEBUG: ValidationComponent - Student loaded ===');
        console.log('student:', student);
        console.log('student.userId:', student.userId);
        console.log('student.firstName:', student.firstName);
        console.log('student.lastName:', student.lastName);
        console.log('==================================================');
        
        this.student = student;
        this.isLoading = false;
      },
      error: (error: any) => {
        console.log('=== DEBUG: ValidationComponent - Error loading student ===');
        console.log('error:', error);
        console.log('=========================================================');
        
        this.error = 'Erreur lors du chargement des détails de l\'étudiant';
        this.isLoading = false;
        console.error('Erreur:', error);
      }
    });
  }

  validateCertificate() {
    if (!this.student || !this.validationNotes.trim()) {
      return;
    }

    console.log('=== DEBUG: ValidationComponent - validateCertificate called with userId:', this.student.userId);
    this.isSubmitting = true;
    this.adminService.validateB2Certificate(this.student.userId, this.validationNotes).subscribe({
      next: (result: any) => {
        console.log('Certificat validé:', result);
        this.router.navigate(['/admin/students']);
      },
      error: (error: any) => {
        this.error = 'Erreur lors de la validation du certificat';
        this.isSubmitting = false;
        console.error('Erreur:', error);
      }
    });
  }

  rejectCertificate() {
    if (!this.student || !this.validationNotes.trim()) {
      return;
    }

    this.isSubmitting = true;
    this.adminService.rejectB2Certificate(this.student.userId, this.validationNotes).subscribe({
      next: (result: any) => {
        console.log('Certificat rejeté:', result);
        this.router.navigate(['/admin/students']);
      },
      error: (error: any) => {
        this.error = 'Erreur lors du rejet du certificat';
        this.isSubmitting = false;
        console.error('Erreur:', error);
      }
    });
  }

  goBack() {
    this.location.back();
  }

  downloadCertificate() {
    if (!this.student || !this.student.b2CertificateFilename) {
      this.error = 'Aucun fichier de certificat disponible';
      return;
    }

    this.adminService.downloadB2Certificate(this.student.userId).subscribe({
      next: (blob: Blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = window.document.createElement('a');
        link.href = url;
        
        // Extraire le nom original du fichier (format: "nom_original|nom_unique" ou juste "nom_original")
        let downloadFilename = this.student?.b2CertificateFilename || 'certificat-b2';
        if (downloadFilename.includes('|')) {
          downloadFilename = downloadFilename.split('|')[0];
        }
        
        link.download = downloadFilename;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: (error: any) => {
        this.error = 'Erreur lors du téléchargement du certificat';
        console.error('Erreur:', error);
      }
    });
  }

  viewCertificate() {
    if (!this.student || !this.student.b2CertificateFilename) {
      this.error = 'Aucun fichier de certificat disponible';
      return;
    }

    this.adminService.downloadB2Certificate(this.student.userId).subscribe({
      next: (blob: Blob) => {
        const url = window.URL.createObjectURL(blob);
        // Ouvrir le fichier dans un nouvel onglet
        window.open(url, '_blank');
        // Nettoyer l'URL après un délai pour libérer la mémoire
        setTimeout(() => window.URL.revokeObjectURL(url), 100);
      },
      error: (error: any) => {
        this.error = 'Erreur lors de l\'ouverture du certificat';
        console.error('Erreur:', error);
      }
    });
  }

  getDisplayFilename(filename: string | undefined): string {
    if (!filename) {
      return 'Aucun fichier';
    }
    // Extraire seulement le nom original pour l'affichage
    if (filename.includes('|')) {
      return filename.split('|')[0];
    }
    return filename;
  }
}
