import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';

export interface GuarantorInfo {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  accountActivated: boolean;
  createdAt: string;
  updatedAt: string;
  roles: string[];
}

@Component({
  selector: 'app-admin-guarantors',
  templateUrl: './guarantors.html',
  styleUrls: ['./guarantors.css'],
  imports: [CommonModule, FormsModule],
  standalone: true
})
export class AdminGuarantorsComponent implements OnInit {
  guarantors: GuarantorInfo[] = [];
  pendingGuarantors: GuarantorInfo[] = [];
  filteredGuarantors: GuarantorInfo[] = [];
  students: any[] = [];
  assignments: any[] = [];
  isLoading = false;
  loadingStudents = false;
  loadingAssignments = false;
  assigning = false;
  deletingGuarantorId: string | null = null;
  error: string | null = null;
  success: string | null = null;
  selectedGuarantor: GuarantorInfo | null = null;
  showDetailsModal = false;
  showAssignmentModal = false;
  activeTab: 'all' | 'pending' | 'assignments' = 'pending'; // Par défaut, afficher les garants en attente

  // Formulaire d'assignation
  assignmentForm = {
    studentId: null as string | null,
    guarantorId: null as string | null
  };

  // Statistiques
  stats = {
    total: 0,
    activated: 0,
    pending: 0
  };

  constructor(
    private adminService: AdminService,
    private router: Router,
    private location: Location,
    private dialogService: DialogService,
    private messageService: MessageService
  ) {}

  ngOnInit() {
    this.loadGuarantors();
    this.loadStudents();
    this.loadAssignments();
  }

  /**
   * Charge tous les garants et les garants en attente
   */
  loadGuarantors() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    // Charger tous les garants
    this.adminService.getAllGuarantors().subscribe({
      next: (guarantors) => {
        this.guarantors = guarantors;
        this.filteredGuarantors = guarantors;
        this.updateStats();
        
        // Charger les garants en attente
        this.adminService.getPendingGuarantors().subscribe({
          next: (pending) => {
            this.pendingGuarantors = pending;
            this.updateStats();
            this.isLoading = false;
            console.log('=== DEBUG: Garants chargés:', guarantors);
            console.log('=== DEBUG: Garants en attente:', pending);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = 'Erreur lors du chargement des garants en attente: ' + (error.error?.message || error.message);
            console.error('=== DEBUG: Erreur chargement garants en attente:', error);
          }
        });
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des garants: ' + (error.error?.message || error.message);
        console.error('=== DEBUG: Erreur chargement garants:', error);
      }
    });
  }

  /**
   * Met à jour les statistiques
   */
  updateStats() {
    this.stats.total = this.guarantors.length;
    this.stats.activated = this.guarantors.filter(g => g.accountActivated).length;
    this.stats.pending = this.pendingGuarantors.length;
  }

  /**
   * Charge tous les étudiants
   */
  loadStudents() {
    this.loadingStudents = true;
    this.adminService.getAllStudentsAsUsers().subscribe({
      next: (students) => {
        this.students = students;
        this.loadingStudents = false;
        console.log('=== DEBUG: Étudiants chargés:', students);
      },
      error: (error) => {
        this.loadingStudents = false;
        console.error('=== DEBUG: Erreur chargement étudiants:', error);
      }
    });
  }

  /**
   * Charge toutes les assignations garant-étudiant
   */
  loadAssignments() {
    this.loadingAssignments = true;
    this.adminService.getGuarantorAssignments().subscribe({
      next: (assignments) => {
        this.assignments = assignments;
        this.loadingAssignments = false;
        console.log('=== DEBUG: Assignations garant-étudiant chargées:', assignments);
      },
      error: (error) => {
        this.loadingAssignments = false;
        console.error('=== DEBUG: Erreur chargement assignations:', error);
      }
    });
  }

  /**
   * Change l'onglet actif
   */
  setActiveTab(tab: 'all' | 'pending' | 'assignments') {
    this.activeTab = tab;
    if (tab === 'all') {
      this.filteredGuarantors = this.guarantors;
    } else if (tab === 'pending') {
      this.filteredGuarantors = this.pendingGuarantors;
    }
    // Pour 'assignments', on affiche la liste des assignations
  }

  /**
   * Ouvre le modal de détails de garant
   */
  openDetailsModal(guarantor: GuarantorInfo) {
    this.selectedGuarantor = guarantor;
    this.showDetailsModal = true;
  }

  /**
   * Ferme tous les modals
   */
  closeModals() {
    this.showDetailsModal = false;
    this.selectedGuarantor = null;
    this.error = null;
  }

  /**
   * Active un compte garant
   */
  activateGuarantor(guarantor: GuarantorInfo) {
    this.dialogService.showConfirm({
      title: 'Activer le compte garant',
      message: `Êtes-vous sûr de vouloir activer le compte de ${guarantor.firstName} ${guarantor.lastName} (${guarantor.email}) ?\n\nLe garant recevra une notification de confirmation.`,
      confirmText: 'Activer',
      cancelText: 'Annuler',
      type: 'warning'
    }).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;

        this.adminService.activateGuarantor(guarantor.id).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = `Le compte de ${guarantor.firstName} ${guarantor.lastName} a été activé avec succès. Une notification a été envoyée.`;
            this.closeModals();
            this.loadGuarantors();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = 'Erreur lors de l\'activation du garant: ' + (error.error?.message || error.message);
          }
        });
      }
    });
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(guarantor: GuarantorInfo): string {
    return guarantor.accountActivated ? 'status-activated' : 'status-pending';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(guarantor: GuarantorInfo): string {
    return guarantor.accountActivated ? 'Activé' : 'En attente';
  }

  /**
   * Ouvre le modal d'assignation étudiant-garant
   */
  openAssignmentModal() {
    this.assignmentForm = {
      studentId: null,
      guarantorId: null
    };
    this.showAssignmentModal = true;
    this.error = null;
  }

  /**
   * Ferme le modal d'assignation
   */
  closeAssignmentModal() {
    this.showAssignmentModal = false;
    this.assignmentForm = {
      studentId: null,
      guarantorId: null
    };
    this.error = null;
  }

  /**
   * Assigne un étudiant à un garant
   */
  assignStudentToGuarantor() {
    if (!this.assignmentForm.studentId || !this.assignmentForm.guarantorId) {
      this.error = 'Veuillez sélectionner un étudiant et un garant';
      return;
    }

    this.assigning = true;
    this.error = null;

    this.adminService.assignStudentToGuarantor({
      studentId: this.assignmentForm.studentId,
      guarantorId: this.assignmentForm.guarantorId
    }).subscribe({
      next: (response) => {
        this.assigning = false;
        this.success = `Étudiant assigné au garant avec succès`;
        this.closeAssignmentModal();
        this.loadAssignments();
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.assigning = false;
        this.error = 'Erreur lors de l\'assignation: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Retourne le nom complet d'un étudiant
   */
  getStudentFullName(student: any): string {
    return `${student.firstName || ''} ${student.lastName || ''}`.trim();
  }

  /**
   * Retourne le nom complet d'un garant
   */
  getGuarantorFullName(guarantor: GuarantorInfo): string {
    return `${guarantor.firstName} ${guarantor.lastName}`;
  }

  /**
   * Retourne la liste des garants activés
   */
  getActivatedGuarantors(): GuarantorInfo[] {
    return this.guarantors.filter(g => g.accountActivated);
  }

  /**
   * Supprime un garant
   */
  deleteGuarantor(guarantor: GuarantorInfo) {
    this.dialogService.showConfirm({
      title: 'Supprimer le garant',
      message: `Êtes-vous sûr de vouloir supprimer le garant ${guarantor.firstName} ${guarantor.lastName} (${guarantor.email}) ?\n\nCette action est irréversible et supprimera toutes les données associées, y compris les assignations aux étudiants.`,
      confirmText: 'Supprimer',
      cancelText: 'Annuler',
      type: 'danger'
    }).then(result => {
      if (result.confirmed) {
        this.deletingGuarantorId = guarantor.id;
        this.error = null;

        this.adminService.deleteGuarantor(guarantor.id).subscribe({
          next: (response) => {
            this.deletingGuarantorId = null;
            this.success = `Le garant ${guarantor.firstName} ${guarantor.lastName} a été supprimé avec succès.`;
            this.loadGuarantors();
            this.loadAssignments();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.deletingGuarantorId = null;
            this.error = 'Erreur lors de la suppression du garant: ' + (error.error?.message || error.message);
            setTimeout(() => this.error = null, 5000);
          }
        });
      }
    });
  }

  /**
   * Retourne à la page précédente
   */
  goBack() {
    this.location.back();
  }
}

