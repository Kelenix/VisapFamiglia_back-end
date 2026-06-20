import { Component, OnInit } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Router } from '@angular/router';
import { AdminService, AdminCreationRequest, AdminCreationResponse } from '../../../services/admin.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-create-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './create-admin.html',
  styleUrls: ['./create-admin.css']
})
export class CreateAdminComponent implements OnInit {
  adminData: AdminCreationRequest = {
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: ''
  };

  isLoading = false;
  error: string | null = null;
  success: string | null = null;
  createdAdmin: AdminCreationResponse | null = null;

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
    this.createdAdmin = null;

    this.adminService.createAdmin(this.adminData).subscribe({
      next: (response: AdminCreationResponse) => {
        this.isLoading = false;
        this.createdAdmin = response;
        this.success = 'Administrateur créé avec succès !';
        this.resetForm();
      },
      error: (error) => {
        this.isLoading = false;
        console.error('Erreur lors de la création de l\'administrateur:', error);
        
        if (error.status === 400) {
          this.error = error.error?.message || 'Données invalides';
        } else if (error.status === 409) {
          this.error = 'Un administrateur avec cet email existe déjà';
        } else if (error.status === 0) {
          this.error = 'Impossible de se connecter au serveur';
        } else {
          this.error = `Erreur lors de la création (${error.status})`;
        }
      }
    });
  }

  private validateForm(): boolean {
    if (!this.adminData.email || !this.adminData.password || 
        !this.adminData.firstName || !this.adminData.lastName) {
      this.error = 'Veuillez remplir tous les champs obligatoires';
      return false;
    }

    if (this.adminData.password.length < 6) {
      this.error = 'Le mot de passe doit contenir au moins 6 caractères';
      return false;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(this.adminData.email)) {
      this.error = 'Veuillez entrer un email valide';
      return false;
    }

    return true;
  }

  resetForm() {
    this.adminData = {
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
}

