import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../../components/ui/back-button/back-button';

@Component({
  selector: 'app-legal-notice',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './legal-notice.html',
  styleUrl: './legal-notice.css'
})
export class LegalNoticeComponent {

}
