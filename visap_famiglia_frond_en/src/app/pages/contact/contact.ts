import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../components/ui/back-button/back-button';

@Component({
  selector: 'app-contact',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './contact.html',
  styleUrl: './contact.css'
})
export class ContactComponent {

}
