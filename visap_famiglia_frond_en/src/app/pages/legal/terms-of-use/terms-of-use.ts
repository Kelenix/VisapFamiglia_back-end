import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../../components/header/header';
import { FooterComponent } from '../../../components/footer/footer';

@Component({
  selector: 'app-terms-of-use',
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './terms-of-use.html',
  styleUrl: './terms-of-use.css'
})
export class TermsOfUseComponent {

}
