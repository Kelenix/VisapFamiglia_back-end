import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { AdminService } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';

interface AgentCreationRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}

interface AgentCreationResponse {
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  secretCode: string;
  message: string;
}

@Component({
  selector: 'app-create-agent',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './create-agent.html',
  styleUrls: ['./create-agent.css']
})
export class CreateAgentComponent implements OnInit {
  agentData: AgentCreationRequest = {
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: ''
  };

  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  createdAgent: AgentCreationResponse | null = null;

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit() {
    if (!this.authService.isAdmin()) {
      this.router.navigate(['/login']);
      return;
    }
  }

  onSubmit() {
    if (!this.validateForm()) {
      return;
    }

    this.isLoading = true;
    this.error = null;
    this.success = null;
    this.createdAgent = null;

    this.adminService.createAgent(this.agentData).subscribe({
      next: (response: AgentCreationResponse) => {
        this.isLoading = false;
        this.createdAgent = response;
        this.success = 'Agent créé avec succès !';
        this.resetForm();
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur lors de la création de l\'agent:', error);
        
        if (error.status === 400) {
          this.error = error.error?.message || 'Données invalides';
        } else if (error.status === 409) {
          this.error = 'Un agent avec cet email existe déjà';
        } else if (error.status === 0) {
          this.error = 'Impossible de se connecter au serveur';
        } else {
          this.error = `Erreur lors de la création (${error.status})`;
        }
      }
    });
  }

  private validateForm(): boolean {
    if (!this.agentData.email || !this.agentData.password || 
        !this.agentData.firstName || !this.agentData.lastName) {
      this.error = 'Veuillez remplir tous les champs obligatoires';
      return false;
    }

    if (this.agentData.password.length < 6) {
      this.error = 'Le mot de passe doit contenir au moins 6 caractères';
      return false;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(this.agentData.email)) {
      this.error = 'Veuillez entrer un email valide';
      return false;
    }

    return true;
  }

  resetForm() {
    this.agentData = {
      email: '',
      password: '',
      firstName: '',
      lastName: '',
      phone: ''
    };
  }

  goBack() {
    this.location.back();
  }

  copySecretCode() {
    if (this.createdAgent?.secretCode) {
      navigator.clipboard.writeText(this.createdAgent.secretCode).then(() => {
        this.success = 'Code secret copié dans le presse-papiers !';
        setTimeout(() => this.success = null, 3000);
      });
    }
  }
}
