import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../components/ui/back-button/back-button';

@Component({
  selector: 'app-university-admission',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './university-admission.html',
  styleUrl: './university-admission.css'
})
export class UniversityAdmissionComponent {

}
