import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../../components/ui/back-button/back-button';

@Component({
  selector: 'app-terms-of-use',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './terms-of-use.html',
  styleUrl: './terms-of-use.css'
})
export class TermsOfUseComponent {

}
