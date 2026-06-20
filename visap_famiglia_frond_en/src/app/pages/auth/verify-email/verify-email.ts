import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-verify-email',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './verify-email.html',
  styleUrl: './verify-email.css'
})
export class VerifyEmailComponent implements OnInit {
  token = '';
  isLoading = true;
  success = false;
  error: string | null = null;

  // Bloc "renvoyer un email"
  resendEmail = '';
  resendIsLoading = false;
  resendMessage: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    if (!this.token) {
      this.isLoading = false;
      this.error = 'Lien de vérification invalide ou manquant.';
      return;
    }
    this.verify();
  }

  private verify() {
    this.authService.verifyEmail(this.token).subscribe({
      next: () => {
        this.isLoading = false;
        this.success = true;
        // Redirection auto vers home après 3s — l'utilisateur peut aussi cliquer
        setTimeout(() => this.router.navigate(['/']), 3000);
      },
      error: (err) => {
        this.isLoading = false;
        this.error = err?.error?.message
          || 'Lien de vérification invalide ou expiré. Vous pouvez demander un nouvel email ci-dessous.';
      }
    });
  }

  onResend() {
    if (!this.resendEmail || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.resendEmail)) {
      this.resendMessage = 'Veuillez saisir un email valide.';
      return;
    }
    this.resendIsLoading = true;
    this.resendMessage = null;
    this.authService.resendVerification(this.resendEmail).subscribe({
      next: (res) => {
        this.resendIsLoading = false;
        this.resendMessage = res?.message
          || 'Si cet email existe et n\'est pas encore vérifié, un nouveau lien vous a été envoyé.';
      },
      error: () => {
        this.resendIsLoading = false;
        // Volontairement le même message qu'en succès (anti-énumération)
        this.resendMessage = 'Si cet email existe et n\'est pas encore vérifié, un nouveau lien vous a été envoyé.';
      }
    });
  }
}
