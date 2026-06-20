import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css'
})
export class ForgotPasswordComponent {
  email = '';
  isLoading = false;
  success = false;
  error: string | null = null;

  constructor(private http: HttpClient) {}

  onSubmit() {
    if (!this.email.trim()) {
      this.error = 'Veuillez saisir votre adresse email.';
      return;
    }
    this.isLoading = true;
    this.error = null;

    this.http.post<{ message: string }>(`${environment.apiUrl}/auth/forgot-password`, { email: this.email })
      .subscribe({
        next: () => {
          this.isLoading = false;
          this.success = true;
        },
        error: () => {
          this.isLoading = false;
          // Toujours afficher le message de succès pour ne pas révéler si l'email existe
          this.success = true;
        }
      });
  }
}
