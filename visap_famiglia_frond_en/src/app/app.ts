import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CustomDialogComponent }    from './components/custom-dialog/custom-dialog.component';
import { FloatingWhatsappComponent } from './components/floating-whatsapp/floating-whatsapp';
import { EmailVerificationBannerComponent } from './components/email-verification-banner/email-verification-banner';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, CustomDialogComponent, FloatingWhatsappComponent, EmailVerificationBannerComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
