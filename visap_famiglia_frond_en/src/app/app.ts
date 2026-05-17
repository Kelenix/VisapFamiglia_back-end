import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CustomDialogComponent }    from './components/custom-dialog/custom-dialog.component';
import { FloatingWhatsappComponent } from './components/floating-whatsapp/floating-whatsapp';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, CustomDialogComponent, FloatingWhatsappComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
