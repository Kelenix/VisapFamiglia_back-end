import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';

@Component({
  selector: 'app-features',
  imports: [CommonModule, RouterModule],
  templateUrl: './features.html',
  styleUrl: './features.css'
})
export class FeaturesComponent {

  constructor(private router: Router) {}

  closeModal() {
    this.router.navigate(['/']);
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }
}
