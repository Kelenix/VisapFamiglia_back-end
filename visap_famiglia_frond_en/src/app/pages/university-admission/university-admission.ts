import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../components/header/header';
import { FooterComponent } from '../../components/footer/footer';

@Component({
  selector: 'app-university-admission',
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './university-admission.html',
  styleUrl: './university-admission.css'
})
export class UniversityAdmissionComponent {

}
