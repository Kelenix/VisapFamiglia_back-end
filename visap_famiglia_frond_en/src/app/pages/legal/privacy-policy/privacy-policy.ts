import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../../components/ui/back-button/back-button';

@Component({
  selector: 'app-privacy-policy',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './privacy-policy.html',
  styleUrl: './privacy-policy.css'
})
export class PrivacyPolicyComponent {

}
