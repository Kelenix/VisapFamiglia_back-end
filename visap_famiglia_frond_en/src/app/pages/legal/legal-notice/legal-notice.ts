import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../../components/header/header';
import { FooterComponent } from '../../../components/footer/footer';

@Component({
  selector: 'app-legal-notice',
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './legal-notice.html',
  styleUrl: './legal-notice.css'
})
export class LegalNoticeComponent {

}
