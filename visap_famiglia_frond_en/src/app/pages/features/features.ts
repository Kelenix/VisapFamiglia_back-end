import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../components/header/header';
import { FooterComponent } from '../../components/footer/footer';

@Component({
  selector: 'app-features',
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './features.html',
  styleUrl: './features.css'
})
export class FeaturesComponent {

}
