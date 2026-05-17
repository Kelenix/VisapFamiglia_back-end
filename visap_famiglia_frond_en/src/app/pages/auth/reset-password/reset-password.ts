import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css'
})
export class ResetPasswordComponent implements OnInit {
  token = '';
  newPassword = '';
  confirmPassword = '';
  showPassword = false;
  isLoading = false;
  success = false;
  error: string | null = null;

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    if (!this.token) {
      this.error = 'Lien de réinitialisation invalide. Veuillez refaire une demande.';
    }
  }

  onSubmit() {
    this.error = null;
    const pw = this.newPassword;
    if (pw.length < 8) {
      this.error = 'Minimum 8 caractères requis.'; return;
    }
    if (!/[A-Z]/.test(pw)) {
      this.error = 'Au moins une lettre majuscule requise.'; return;
    }
    if (!/[a-z]/.test(pw)) {
      this.error = 'Au moins une lettre minuscule requise.'; return;
    }
    if (!/[0-9]/.test(pw)) {
      this.error = 'Au moins un chiffre requis.'; return;
    }
    if (!/[^A-Za-z0-9]/.test(pw)) {
      this.error = 'Au moins un caractère spécial requis (!@#$%...).'; return;
    }
    if (pw !== this.confirmPassword) {
      this.error = 'Les mots de passe ne correspondent pas.'; return;
    }

    this.isLoading = true;
    this.http.post<{ message: string }>(`${environment.apiUrl}/auth/reset-password`, {
      token: this.token,
      newPassword: this.newPassword
    }).subscribe({
      next: () => {
        this.isLoading = false;
        this.success = true;
        setTimeout(() => this.router.navigate(['/login']), 3000);
      },
      error: (err) => {
        this.isLoading = false;
        this.error = err?.error?.message || 'Lien invalide ou expiré. Veuillez refaire une demande.';
      }
    });
  }
}
