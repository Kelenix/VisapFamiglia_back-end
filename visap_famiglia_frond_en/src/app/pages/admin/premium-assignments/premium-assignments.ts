import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NotificationService, PremiumStudent, PremiumAssignment } from '../../../services/notification.service';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';

@Component({
  selector: 'app-premium-assignments',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './premium-assignments.html',
  styleUrls: ['./premium-assignments.css']
})
export class PremiumAssignmentsComponent implements OnInit {

  // Données
  premiumStudents: PremiumStudent[] = [];
  agents: any[] = [];
  assignments: PremiumAssignment[] = [];

  // États de chargement
  loadingStudents = false;
  loadingAgents = false;
  loadingAssignments = false;
  assigning = false;

  // Formulaire d'assignation
  assignmentForm = {
    studentId: null as string | null,
    agentId: null as string | null,
    assignmentReason: '',
    adminNotes: ''
  };

  // Messages
  success = '';
  error = '';
  private successTimeout: any = null;
  private errorTimeout: any = null;

  // Modals
  showAssignmentModal = false;
  showAssignmentDetailsModal = false;
  showEndAssignmentModal = false;
  selectedAssignment: PremiumAssignment | null = null;
  assignmentToEnd: PremiumAssignment | null = null;
  endAssignmentReason = '';

  constructor(
    private notificationService: NotificationService,
    private adminService: AdminService,
    private dialogService: DialogService,
    private messageService: MessageService,
    private location: Location
  ) { }

  /**
   * Affiche un message de succès et le fait disparaître après 5 secondes
   */
  setSuccess(message: string): void {
    // Annuler le timeout précédent s'il existe
    if (this.successTimeout) {
      clearTimeout(this.successTimeout);
    }
    
    this.success = message;
    this.error = ''; // Effacer les erreurs
    
    // Faire disparaître le message après 5 secondes
    this.successTimeout = setTimeout(() => {
      this.success = '';
      this.successTimeout = null;
    }, 5000);
  }

  /**
   * Affiche un message d'erreur et le fait disparaître après 5 secondes
   */
  setError(message: string): void {
    // Annuler le timeout précédent s'il existe
    if (this.errorTimeout) {
      clearTimeout(this.errorTimeout);
    }
    
    this.error = message;
    this.success = ''; // Effacer les succès
    
    // Faire disparaître le message après 5 secondes
    this.errorTimeout = setTimeout(() => {
      this.error = '';
      this.errorTimeout = null;
    }, 5000);
  }

  ngOnInit(): void {
    this.loadData();
  }

  /**
   * Charge toutes les données nécessaires
   */
  loadData(): void {
    this.loadPremiumStudents();
    this.loadAgents();
    this.loadAssignments();
  }

  /**
   * Charge les étudiants
   */
  loadPremiumStudents(): void {
    this.loadingStudents = true;
    this.error = '';
    console.log('=== DEBUG: Début du chargement des étudiants ===');
    
    this.notificationService.getPremiumStudents().subscribe({
      next: (students) => {
        console.log('=== DEBUG: Étudiants reçus du backend:', students);
        console.log('=== DEBUG: Nombre d\'étudiants:', students.length);
        this.premiumStudents = students;
        this.loadingStudents = false;
        
        if (students.length === 0) {
          console.warn('=== DEBUG: Aucun étudiant disponible pour assignation ===');
          this.setError('Aucun étudiant disponible pour assignation. Vérifiez qu\'il y a des étudiants dans le système.');
        } else {
          // Effacer le message d'erreur s'il y a des étudiants
          this.error = '';
          if (this.errorTimeout) {
            clearTimeout(this.errorTimeout);
            this.errorTimeout = null;
          }
        }
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du chargement des étudiants:', error);
        console.error('=== DEBUG: Détails de l\'erreur:', {
          status: error.status,
          statusText: error.statusText,
          message: error.message,
          error: error.error
        });
        this.setError('Erreur lors du chargement des étudiants: ' + (error.error?.message || error.message || 'Erreur inconnue'));
        this.loadingStudents = false;
      }
    });
  }

  /**
   * Charge les agents
   */
  loadAgents(): void {
    this.loadingAgents = true;
    this.adminService.getAllAgents().subscribe({
      next: (agents) => {
        this.agents = agents;
        this.loadingAgents = false;
        console.log('=== DEBUG: Agents chargés:', agents.length);
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du chargement des agents:', error);
        this.setError('Erreur lors du chargement des agents');
        this.loadingAgents = false;
      }
    });
  }

  /**
   * Charge les assignations
   */
  loadAssignments(): void {
    this.loadingAssignments = true;
    this.notificationService.getPremiumAssignments().subscribe({
      next: (assignments) => {
        console.log('=== DEBUG: Assignations reçues du backend:', assignments.length);
        
        // Utiliser un Map pour garantir l'unicité absolue basée sur l'ID
        const uniqueMap = new Map<string, PremiumAssignment>();
        
        assignments.forEach(assignment => {
          if (assignment && assignment.id) {
            // Si l'ID n'existe pas déjà, ajouter l'assignation
            if (!uniqueMap.has(assignment.id)) {
              uniqueMap.set(assignment.id, assignment);
            } else {
              console.warn('=== DEBUG: Doublon détecté et ignoré - ID:', assignment.id);
            }
          }
        });
        
        // Convertir le Map en tableau
        const uniqueAssignments = Array.from(uniqueMap.values());
        
        this.assignments = uniqueAssignments;
        this.loadingAssignments = false;
        console.log('=== DEBUG: Assignations uniques affichées:', uniqueAssignments.length);
        
        // Afficher un avertissement si des doublons ont été détectés
        if (assignments.length !== uniqueAssignments.length) {
          console.warn('=== DEBUG: ' + (assignments.length - uniqueAssignments.length) + ' doublon(s) détecté(s) et supprimé(s)');
        }
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors du chargement des assignations:', error);
        this.setError('Erreur lors du chargement des assignations');
        this.loadingAssignments = false;
      }
    });
  }

  /**
   * Ouvre le modal d'assignation
   */
  openAssignmentModal(): void {
    this.assignmentForm = {
      studentId: null,
      agentId: null,
      assignmentReason: '',
      adminNotes: ''
    };
    this.showAssignmentModal = true;
    // Annuler les timeouts et effacer les messages
    if (this.errorTimeout) {
      clearTimeout(this.errorTimeout);
      this.errorTimeout = null;
    }
    if (this.successTimeout) {
      clearTimeout(this.successTimeout);
      this.successTimeout = null;
    }
    this.error = '';
    this.success = '';
  }

  /**
   * Ferme le modal d'assignation
   */
  closeAssignmentModal(): void {
    this.showAssignmentModal = false;
    this.assignmentForm = {
      studentId: null,
      agentId: null,
      assignmentReason: '',
      adminNotes: ''
    };
  }

  /**
   * Valide le formulaire d'assignation
   */
  isAssignmentFormValid(): boolean {
    return !!(this.assignmentForm.studentId && this.assignmentForm.agentId);
  }

  /**
   * Soumet l'assignation
   */
  submitAssignment(event?: Event): void {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }
    
    // PROTECTION CONTRE LA DOUBLE SOUMISSION
    if (this.assigning) {
      console.warn('=== DEBUG: Tentative de double soumission bloquée ===');
      return;
    }
    
    console.log('=== DEBUG: submitAssignment appelé ===');
    console.log('assignmentForm:', this.assignmentForm);
    console.log('isAssignmentFormValid():', this.isAssignmentFormValid());
    
    if (!this.isAssignmentFormValid()) {
      this.setError('Veuillez sélectionner un étudiant et un agent');
      return;
    }

    this.assigning = true;
    // Annuler les timeouts et effacer les messages
    if (this.errorTimeout) {
      clearTimeout(this.errorTimeout);
      this.errorTimeout = null;
    }
    if (this.successTimeout) {
      clearTimeout(this.successTimeout);
      this.successTimeout = null;
    }
    this.error = '';
    this.success = '';

    // Les IDs sont des strings (UUID)
    const studentId = String(this.assignmentForm.studentId!);
    const agentId = String(this.assignmentForm.agentId!);

    console.log('=== DEBUG: IDs convertis ===');
    console.log('studentId:', studentId, typeof studentId);
    console.log('agentId:', agentId, typeof agentId);

    this.notificationService.assignPremiumStudent({
      studentId: studentId,
      agentId: agentId,
      assignmentReason: this.assignmentForm.assignmentReason || 'Assignation premium par l\'administrateur',
      adminNotes: this.assignmentForm.adminNotes
    }).subscribe({
      next: (response) => {
        console.log('=== DEBUG: Assignation créée avec succès:', response);
        this.setSuccess(this.messageService.getAssignmentSuccessMessage(
          response.assignment.student.firstName,
          response.assignment.student.lastName,
          response.assignment.agent.firstName,
          response.assignment.agent.lastName
        ));
        this.assigning = false;
        this.closeAssignmentModal();
        this.loadAssignments(); // Recharger les assignations
      },
      error: (error) => {
        console.error('=== DEBUG: Erreur lors de l\'assignation:', error);
        console.error('=== DEBUG: Détails de l\'erreur:', {
          status: error.status,
          statusText: error.statusText,
          message: error.message,
          error: error.error
        });
        this.setError(error.error?.message || error.message || 'Erreur lors de l\'assignation');
        this.assigning = false;
      }
    });
  }

  /**
   * Ouvre le modal de détails d'assignation
   */
  viewAssignmentDetails(assignment: PremiumAssignment): void {
    this.selectedAssignment = assignment;
    this.showAssignmentDetailsModal = true;
  }

  /**
   * Ferme le modal de détails
   */
  closeAssignmentDetailsModal(): void {
    this.showAssignmentDetailsModal = false;
    this.selectedAssignment = null;
  }

  /**
   * Ouvre la modal pour terminer une assignation
   */
  openEndAssignmentModal(assignment: PremiumAssignment): void {
    this.assignmentToEnd = assignment;
    this.endAssignmentReason = '';
    this.showEndAssignmentModal = true;
  }

  /**
   * Ferme la modal de fin d'assignation
   */
  closeEndAssignmentModal(): void {
    this.showEndAssignmentModal = false;
    this.assignmentToEnd = null;
    this.endAssignmentReason = '';
  }

  /**
   * Termine une assignation
   */
  endAssignment(): void {
    if (!this.assignmentToEnd || !this.endAssignmentReason.trim()) {
      return;
    }

    this.dialogService.showAssignmentEndConfirm(
      this.assignmentToEnd.student.firstName,
      this.assignmentToEnd.student.lastName,
      this.assignmentToEnd.agent.firstName,
      this.assignmentToEnd.agent.lastName
    ).then((confirmed) => {
      if (confirmed) {
        this.notificationService.endPremiumAssignment(this.assignmentToEnd!.id, this.endAssignmentReason).subscribe({
          next: (response) => {
            console.log('=== DEBUG: Assignation terminée:', response);
            this.setSuccess(this.messageService.getAssignmentEndMessage(
              this.assignmentToEnd!.student.firstName,
              this.assignmentToEnd!.student.lastName
            ));
            this.closeEndAssignmentModal();
            this.loadAssignments(); // Recharger les assignations
          },
          error: (error) => {
            console.error('=== DEBUG: Erreur lors de la fin d\'assignation:', error);
            this.setError(error.error?.message || 'Erreur lors de la fin d\'assignation');
          }
        });
      }
    });
  }

  /**
   * Obtient le nom complet d'un utilisateur
   */
  getFullName(firstName: string, lastName: string): string {
    return `${firstName} ${lastName}`;
  }

  /**
   * Obtient l'email d'un utilisateur
   */
  getEmail(email: string): string {
    return email;
  }

  /**
   * Obtient le statut d'assignation formaté
   */
  getAssignmentStatus(status: string): string {
    const statusMap: { [key: string]: string } = {
      'ACTIVE': 'Actif',
      'INACTIVE': 'Inactif',
      'COMPLETED': 'Terminé',
      'SUSPENDED': 'Suspendu'
    };
    return statusMap[status] || status;
  }

  /**
   * Obtient la classe CSS pour le statut
   */
  getStatusClass(status: string): string {
    const classMap: { [key: string]: string } = {
      'ACTIVE': 'status-active',
      'INACTIVE': 'status-inactive',
      'COMPLETED': 'status-completed',
      'SUSPENDED': 'status-suspended'
    };
    return classMap[status] || 'status-unknown';
  }

  /**
   * Formate une date
   */
  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  /**
   * Rafraîchit les données
   */
  refresh(): void {
    this.loadData();
  }

  /**
   * Retourne à la page précédente
   */
  goBack(): void {
    this.location.back();
  }
}
