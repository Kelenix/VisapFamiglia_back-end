import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../components/header/header';
import { FooterComponent } from '../../components/footer/footer';

@Component({
  selector: 'app-visa-procedure',
  imports: [CommonModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './visa-procedure.html',
  styleUrl: './visa-procedure.css'
})
export class VisaProcedureComponent {

}
