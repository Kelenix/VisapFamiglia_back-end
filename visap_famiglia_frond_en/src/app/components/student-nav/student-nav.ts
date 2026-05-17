import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-student-nav',
  imports: [CommonModule, RouterModule],
  templateUrl: './student-nav.html',
  styleUrl: './student-nav.css'
})
export class StudentNavComponent implements OnInit {

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    // Initialisation du composant
  }

  /**
   * Déconnexion de l'utilisateur
   */
  logout() {
    this.authService.logout();
    this.router.navigate(['/']);
  }

  /**
   * Gère la sélection d'action dans le menu mobile
   */
  onMobileActionSelect(event: Event) {
    const select = event.target as HTMLSelectElement;
    const value = select.value;
    
    if (value === 'logout') {
      this.logout();
    } else if (value && value.startsWith('/')) {
      this.router.navigate([value]);
    }
    
    // Réinitialiser le select
    select.value = '';
  }

}
