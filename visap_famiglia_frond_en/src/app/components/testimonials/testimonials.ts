import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface TestimonialItem {
  id: string;
  authorName: string;
  authorRole: string;
  text: string;
  sortOrder: number;
  active: boolean;
}

/** Donnees statiques de secours si l'API ne repond pas. */
const FALLBACK_TESTIMONIALS: TestimonialItem[] = [
  { id: '1', authorName: 'Sarah K.', authorRole: 'Étudiante en Master', text: "Grâce à VisApp Famiglia, sous leurs anciens noms Visto Applicazione j'ai pu obtenir mon visa étudiant en seulement 6 mois car j'avais peur vu mon âge avancé. vraiment merci à vous.", sortOrder: 1, active: true },
  { id: '2', authorName: 'Jean M.', authorRole: "Parent d'étudiant", text: "Un grand merci à l'équipe pour leur professionnalisme. Le suivi était parfait du début à la fin. Je recommande VisApp Famiglia à tous les parents d'étudiants.", sortOrder: 2, active: true },
  { id: '3', authorName: 'M. NANA', authorRole: 'Garant Financier', text: "Bravo pour l'initiative j'ai beaucoup apprecié la transparance et je serai ravi de faire partie de votre equipe de garant financier pour les prochaines sessions merci d'avance.", sortOrder: 3, active: true },
  { id: '4', authorName: 'Manu R.', authorRole: 'Étudiant en Licence', text: "L'accompagnement personnalisé m'a permis d'éviter beaucoup d'erreurs dans ma procédure de visa. et j'ai pu obtenir mon visa en seulement 2 mois. Merci VisApp Famiglia.", sortOrder: 4, active: true }
];

@Component({
  selector: 'app-testimonials',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './testimonials.html',
  styleUrl: './testimonials.css'
})
export class TestimonialsComponent implements OnInit {
  testimonials: TestimonialItem[] = [];

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.http.get<TestimonialItem[]>(`${environment.apiUrl}/testimonials/public`)
      .subscribe({
        next: (data) => {
          this.testimonials = data && data.length > 0 ? data : FALLBACK_TESTIMONIALS;
        },
        error: () => {
          this.testimonials = FALLBACK_TESTIMONIALS;
        }
      });
  }
}
