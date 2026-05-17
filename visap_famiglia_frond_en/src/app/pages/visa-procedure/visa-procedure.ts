import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButton } from '../../components/ui/back-button/back-button';

@Component({
  selector: 'app-visa-procedure',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './visa-procedure.html',
  styleUrl: './visa-procedure.css'
})
export class VisaProcedureComponent {

}
