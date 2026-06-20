import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MessagingService, CreateConversationRequest } from '../../services/messaging.service';
import { AdminService } from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';

interface UserOption {
  id: string;
  email: string;
  name: string;
  role: string;
}

@Component({
  selector: 'app-new-conversation',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './new-conversation.html',
  styleUrl: './new-conversation.css'
})
export class NewConversationComponent implements OnInit, OnDestroy {
  users: UserOption[] = [];
  selectedUserId: string | null = null;
  subject = '';
  initialMessage = '';
  loading = false;
  creating = false;
  error: string | null = null;
  currentUserRole: string | null = null;
  dashboardRoute: string = '';

  /** Id du destinataire à pré-sélectionner (via query param ?studentId=... ou ?recipientId=...) */
  private prefilledRecipientId: string | null = null;

  constructor(
    private messagingService: MessagingService,
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    document.body.classList.add('messaging-page');
    document.documentElement.classList.add('messaging-page');

    // Lecture du destinataire pré-sélectionné depuis l'URL (rétrocompat : studentId ou recipientId)
    const qp = this.route.snapshot.queryParamMap;
    this.prefilledRecipientId = qp.get('studentId') || qp.get('recipientId');

    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        if (user?.roles && user.roles.length > 0) {
          this.currentUserRole = user.roles[0];
          this.loadUsers();
          this.determineDashboardRoute();
        }
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement de l\'utilisateur';
        console.error(err);
      }
    });
  }

  /** Applique la sélection pré-remplie si l'utilisateur cible est dans la liste chargée. */
  private applyPrefilledSelection(): void {
    if (!this.prefilledRecipientId) return;
    const match = this.users.find(u => u.id === this.prefilledRecipientId);
    if (match) {
      this.selectedUserId = match.id;
    }
  }

  ngOnDestroy(): void {
    document.body.classList.remove('messaging-page');
    document.documentElement.classList.remove('messaging-page');
  }

  determineDashboardRoute(): void {
    if (this.currentUserRole === 'ROLE_ETUDIANT') {
      this.dashboardRoute = '/student/dashboard';
    } else if (this.currentUserRole === 'ROLE_AGENT') {
      this.dashboardRoute = '/agent';
    } else if (this.currentUserRole === 'ROLE_ADMIN') {
      this.dashboardRoute = '/admin';
    } else if (this.currentUserRole === 'ROLE_PARENT') {
      this.dashboardRoute = '/parent/dashboard';
    } else if (this.currentUserRole === 'ROLE_GARANT') {
      this.dashboardRoute = '/guarantor/dashboard';
    }
  }

  goToDashboard(): void {
    if (this.dashboardRoute) {
      this.router.navigate([this.dashboardRoute]);
    } else {
      this.router.navigate(['/messaging']);
    }
  }

  loadUsers(): void {
    this.loading = true;
    this.error = null;
    
    if (this.currentUserRole === 'ROLE_ETUDIANT') {
      // Les étudiants peuvent contacter les agents et leur garant assigné
      let agentsLoaded = false;
      let guarantorLoaded = false;
      const initialUsers: UserOption[] = [];
      
      const checkComplete = () => {
        if (agentsLoaded && guarantorLoaded) {
          this.users = initialUsers;
          this.applyPrefilledSelection();
          this.loading = false;
          if (this.users.length === 0) {
            this.error = null;
          }
        }
      };

      // Charger les agents
      this.adminService.getAllAgents().subscribe({
        next: (agents) => {
          if (agents && Array.isArray(agents)) {
            const agentUsers = agents.map((agent: any) => ({
              id: agent.id,
              email: agent.email,
              name: `${agent.firstName || ''} ${agent.lastName || ''}`.trim() || agent.email,
              role: 'Agent'
            }));
            initialUsers.push(...agentUsers);
          }
          agentsLoaded = true;
          checkComplete();
        },
        error: (err) => {
          console.error('Erreur lors du chargement des agents:', err);
          agentsLoaded = true;
          checkComplete();
        }
      });
      
      // Charger le garant assigné
      this.adminService.getMyAssignedGuarantor().subscribe({
        next: (guarantor) => {
          if (guarantor && guarantor.guarantorId) {
            const guarantorUser: UserOption = {
              id: guarantor.guarantorId,
              email: guarantor.guarantorEmail,
              name: `${guarantor.guarantorFirstName || ''} ${guarantor.guarantorLastName || ''}`.trim() || guarantor.guarantorEmail,
              role: 'Garant'
            };
            initialUsers.push(guarantorUser);
          }
          guarantorLoaded = true;
          checkComplete();
        },
        error: (err) => {
          console.error('Erreur lors du chargement du garant:', err);
          guarantorLoaded = true;
          checkComplete();
        }
      });
    } else if (this.currentUserRole === 'ROLE_AGENT') {
      // Les agents peuvent contacter les étudiants
      this.adminService.getAllStudentsAsUsers().subscribe({
        next: (students) => {
          if (students && Array.isArray(students)) {
            this.users = students.map((student: any) => ({
              id: student.id,
              email: student.email,
              name: `${student.firstName || ''} ${student.lastName || ''}`.trim() || student.email,
              role: 'Étudiant'
            }));
          } else {
            this.users = [];
          }
          this.applyPrefilledSelection();
          this.loading = false;
          // Pas d'erreur si la liste est vide, c'est normal
          if (this.users.length === 0) {
            this.error = null;
          }
        },
        error: (err) => {
          console.error('Erreur lors du chargement des étudiants', err);
          // En cas d'erreur, afficher une liste vide plutôt qu'une erreur
          this.users = [];
          this.loading = false;
          this.error = null; // Pas d'erreur affichée, juste une liste vide
        }
      });
    } else if (this.currentUserRole === 'ROLE_ADMIN') {
      // Les admins peuvent contacter les étudiants et les agents
      let studentsLoaded = false;
      let agentsLoaded = false;
      const initialUsers: UserOption[] = [];
      
      const checkComplete = () => {
        if (studentsLoaded && agentsLoaded) {
          this.users = initialUsers;
          this.applyPrefilledSelection();
          this.loading = false;
          // Pas d'erreur si la liste est vide, c'est normal
          if (this.users.length === 0) {
            this.error = null;
          }
        }
      };
      
      this.adminService.getAllStudentsAsUsers().subscribe({
        next: (students) => {
          if (students && Array.isArray(students)) {
            const studentUsers = students.map((student: any) => ({
              id: student.id,
              email: student.email,
              name: `${student.firstName || ''} ${student.lastName || ''}`.trim() || student.email,
              role: 'Étudiant'
            }));
            initialUsers.push(...studentUsers);
          }
          studentsLoaded = true;
          checkComplete();
        },
        error: (err) => {
          console.error('Erreur lors du chargement des étudiants', err);
          studentsLoaded = true;
          checkComplete();
        }
      });
      
      this.adminService.getAllAgents().subscribe({
        next: (agents) => {
          if (agents && Array.isArray(agents)) {
            const agentUsers = agents.map((agent: any) => ({
              id: agent.id,
              email: agent.email,
              name: `${agent.firstName || ''} ${agent.lastName || ''}`.trim() || agent.email,
              role: 'Agent'
            }));
            initialUsers.push(...agentUsers);
          }
          agentsLoaded = true;
          checkComplete();
        },
        error: (err) => {
          console.error('Erreur lors du chargement des agents', err);
          agentsLoaded = true;
          checkComplete();
        }
      });
    } else if (this.currentUserRole === 'ROLE_GARANT') {
      // Les garants peuvent contacter leurs étudiants assignés
      this.adminService.getMyAssignedStudents().subscribe({
        next: (students) => {
          if (students && Array.isArray(students)) {
            this.users = students.map((student: any) => ({
              id: student.studentId,
              email: student.studentEmail,
              name: `${student.studentFirstName || ''} ${student.studentLastName || ''}`.trim() || student.studentEmail,
              role: 'Étudiant'
            }));
          } else {
            this.users = [];
          }
          this.applyPrefilledSelection();
          this.loading = false;
          if (this.users.length === 0) {
            this.error = null;
          }
        },
        error: (err) => {
          console.error('Erreur lors du chargement des étudiants assignés', err);
          this.users = [];
          this.loading = false;
          this.error = null;
        }
      });
    }
  }

  createConversation(): void {
    if (!this.selectedUserId || this.creating) return;

    this.creating = true;
    this.error = null;

    const request: CreateConversationRequest = {
      recipientId: this.selectedUserId,
      subject: this.subject.trim() || undefined,
      initialMessage: this.initialMessage.trim() || undefined
    };

    this.messagingService.createConversation(request).subscribe({
      next: (conversation) => {
        this.router.navigate(['/messaging', conversation.id]);
      },
      error: (err) => {
        console.error('Erreur lors de la création de la conversation:', err);
        // Afficher un message d'erreur plus détaillé
        if (err.error && err.error.message) {
          this.error = err.error.message;
        } else if (err.error && err.error.error) {
          this.error = err.error.error;
        } else {
          this.error = 'Erreur lors de la création de la conversation. Veuillez réessayer.';
        }
        this.creating = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/messaging']);
  }
}

