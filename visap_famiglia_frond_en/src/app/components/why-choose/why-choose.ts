import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface ServiceItem {
  id: string;
  title: string;
  description: string;
  iconClass: string;
  iconColor: string;
  sortOrder: number;
  active: boolean;
}

/** Donnees statiques de secours si l'API ne repond pas. */
const FALLBACK_SERVICES: ServiceItem[] = [
  { id: '1', title: 'Admission Universitaire', description: "Assistance pour trouver et obtenir votre admission dans une université italienne.", iconClass: 'fas fa-graduation-cap', iconColor: 'green', sortOrder: 1, active: true },
  { id: '2', title: 'Procédure de Visa', description: "Accompagnement personnalisé pour toutes les étapes de votre demande de visa.", iconClass: 'fas fa-plane', iconColor: 'red', sortOrder: 2, active: true },
  { id: '3', title: 'Garanties Financières', description: 'Mise en relation avec des garants financiers de confiance.', iconClass: 'fas fa-dollar-sign', iconColor: 'green', sortOrder: 3, active: true },
  { id: '4', title: 'Hébergement', description: "Solutions d'hébergement adaptées à votre situation et votre budget.", iconClass: 'fas fa-home', iconColor: 'red', sortOrder: 4, active: true },
  { id: '5', title: 'Support Multilingue', description: 'Assistance disponible en français, anglais et italien.', iconClass: 'fas fa-comments', iconColor: 'green', sortOrder: 5, active: true },
  { id: '6', title: 'Suivi Personnalisé', description: "Un agent dédié pour vous accompagner tout au long de votre procédure.", iconClass: 'fas fa-user-tie', iconColor: 'red', sortOrder: 6, active: true }
];

@Component({
  selector: 'app-why-choose',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './why-choose.html',
  styleUrl: './why-choose.css'
})
export class WhyChooseComponent implements OnInit {
  services: ServiceItem[] = [];

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.http.get<ServiceItem[]>(`${environment.apiUrl}/site-services/public`)
      .subscribe({
        next: (data) => {
          this.services = data && data.length > 0 ? data : FALLBACK_SERVICES;
        },
        error: () => {
          this.services = FALLBACK_SERVICES;
        }
      });
  }
}
