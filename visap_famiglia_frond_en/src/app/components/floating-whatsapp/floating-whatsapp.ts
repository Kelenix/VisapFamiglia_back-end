import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-floating-whatsapp',
  standalone: true,
  imports: [CommonModule],
  template: `
    <a *ngIf="whatsappUrl"
       [href]="whatsappUrl"
       target="_blank"
       rel="noopener noreferrer"
       class="floating-whatsapp"
       aria-label="Rejoindre WhatsApp">
      <i class="fab fa-whatsapp"></i>
    </a>
  `,
  styles: [`
    .floating-whatsapp {
      position: fixed;
      bottom: 24px;
      right: 24px;
      width: 56px;
      height: 56px;
      background: #25D366;
      color: #fff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      text-decoration: none;
      box-shadow: 0 4px 16px rgba(37,211,102,.5);
      z-index: 9999;
      transition: transform .2s, box-shadow .2s;
    }
    .floating-whatsapp:hover {
      transform: scale(1.1);
      box-shadow: 0 6px 24px rgba(37,211,102,.7);
    }
    @media (max-width: 480px) {
      .floating-whatsapp { width: 48px; height: 48px; font-size: 24px; bottom: 16px; right: 16px; }
    }
  `]
})
export class FloatingWhatsappComponent implements OnInit {
  whatsappUrl = '';

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/hero`)
      .subscribe({
        next: (config) => {
          this.whatsappUrl = config['social.whatsapp.url'] || config['hero.whatsapp.url'] || '';
        },
        error: () => {}
      });
  }
}
