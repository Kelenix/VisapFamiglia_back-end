import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { DialogService } from '../../../services/dialog.service';
import { MessageService } from '../../../services/message.service';

export interface AgentInfo {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  secretCode?: string;
  createdAt: string;
  updatedAt: string;
  roles: string[];
}

@Component({
  selector: 'app-admin-agents',
  templateUrl: './agents.html',
  styleUrls: ['./agents.css'],
  imports: [CommonModule, FormsModule],
  standalone: true
})
export class AdminAgentsComponent implements OnInit {
  agents: AgentInfo[] = [];
  filteredAgents: AgentInfo[] = [];
  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  selectedAgent: AgentInfo | null = null;
  showCreateModal = false;
  showEditModal = false;
  showDetailsModal = false;

  // Formulaire de création/modification
  agentForm = {
    email: '',
    password: '',
    firstName: '',
    lastName: ''
  };

  // Statistiques
  stats = {
    total: 0,
    active: 0,
    inactive: 0
  };

  constructor(
    private adminService: AdminService,
    private router: Router,
    private location: Location,
    private dialogService: DialogService,
    private messageService: MessageService
  ) {}

  ngOnInit() {
    this.loadAgents();
  }

  /**
   * Charge tous les agents
   */
  loadAgents() {
    this.isLoading = true;
    this.error = null;
    this.success = null;

    this.adminService.getAllAgents().subscribe({
      next: (agents) => {
        this.agents = agents;
        this.filteredAgents = agents;
        this.updateStats();
        this.isLoading = false;
        console.log('=== DEBUG: Agents chargés:', agents);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors du chargement des agents: ' + (error.error?.message || error.message);
        console.error('=== DEBUG: Erreur chargement agents:', error);
      }
    });
  }

  /**
   * Met à jour les statistiques
   */
  updateStats() {
    this.stats.total = this.agents.length;
    this.stats.active = this.agents.length; // Tous les agents sont actifs pour l'instant
    this.stats.inactive = 0;
  }

  /**
   * Ouvre le modal de création d'agent
   */
  openCreateModal() {
    this.agentForm = {
      email: '',
      password: '',
      firstName: '',
      lastName: ''
    };
    this.showCreateModal = true;
    this.error = null;
  }

  /**
   * Ouvre le modal de modification d'agent
   */
  openEditModal(agent: AgentInfo) {
    this.selectedAgent = agent;
    this.agentForm = {
      email: agent.email,
      password: '', // Ne pas pré-remplir le mot de passe
      firstName: agent.firstName,
      lastName: agent.lastName
    };
    this.showEditModal = true;
    this.error = null;
  }

  /**
   * Ouvre le modal de détails d'agent
   */
  openDetailsModal(agent: AgentInfo) {
    this.selectedAgent = agent;
    this.showDetailsModal = true;
  }

  /**
   * Ferme tous les modals
   */
  closeModals() {
    this.showCreateModal = false;
    this.showEditModal = false;
    this.showDetailsModal = false;
    this.selectedAgent = null;
    this.error = null;
  }

  /**
   * Crée un nouvel agent
   */
  createAgent() {
    if (!this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;

    this.adminService.createAgent(this.agentForm).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = this.messageService.getAgentCreationMessage(response.email);
        this.closeModals();
        this.loadAgents();
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la création de l\'agent: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Met à jour un agent
   */
  updateAgent() {
    if (!this.selectedAgent || !this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;

    // Préparer les données de mise à jour (exclure le mot de passe vide)
    const updateData: any = {
      firstName: this.agentForm.firstName,
      lastName: this.agentForm.lastName,
      email: this.agentForm.email
    };

    this.adminService.updateAgent(this.selectedAgent.id, updateData).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.success = 'Agent modifié avec succès';
        this.closeModals();
        this.loadAgents();
        setTimeout(() => this.success = null, 5000);
      },
      error: (error) => {
        this.isLoading = false;
        this.error = 'Erreur lors de la modification de l\'agent: ' + (error.error?.message || error.message);
      }
    });
  }

  /**
   * Supprime un agent
   */
  deleteAgent(agent: AgentInfo) {
    this.dialogService.showAgentDeletionConfirm(agent.email, agent.firstName, agent.lastName).then(result => {
      if (result.confirmed) {
        this.isLoading = true;
        this.error = null;

        this.adminService.deleteAgent(agent.id).subscribe({
          next: (response) => {
            this.isLoading = false;
            this.success = this.messageService.getAgentDeletionMessage(agent.email);
            this.loadAgents();
            setTimeout(() => this.success = null, 5000);
          },
          error: (error) => {
            this.isLoading = false;
            this.error = 'Erreur lors de la suppression de l\'agent: ' + (error.error?.message || error.message);
          }
        });
      }
    });
  }

  /**
   * Valide le formulaire
   */
  validateForm(): boolean {
    if (!this.agentForm.email || !this.agentForm.firstName || !this.agentForm.lastName) {
      this.error = 'Veuillez remplir tous les champs obligatoires';
      return false;
    }

    if (!this.agentForm.email.includes('@')) {
      this.error = 'Veuillez saisir une adresse email valide';
      return false;
    }

    // Pour la création, le mot de passe est obligatoire
    if (this.showCreateModal && !this.agentForm.password) {
      this.error = 'Le mot de passe est obligatoire pour créer un agent';
      return false;
    }

    return true;
  }

  /**
   * Retourne la classe CSS du statut
   */
  getStatusClass(agent: AgentInfo): string {
    // Pour l'instant, tous les agents sont considérés comme actifs
    return 'status-active';
  }

  /**
   * Retourne le texte du statut
   */
  getStatusText(agent: AgentInfo): string {
    return 'Actif';
  }

  /**
   * Retourne à la page précédente
   */
  goBack() {
    this.location.back();
  }
}
