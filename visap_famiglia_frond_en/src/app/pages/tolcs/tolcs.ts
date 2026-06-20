import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { HeaderComponent } from '../../components/header/header';
import { FooterComponent } from '../../components/footer/footer';

interface ExamCategory {
  id: string;
  icon: string;
  title: string;
  subtitle: string;
  description: string;
  color: string;
}

@Component({
  selector: 'app-tolcs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, HeaderComponent, FooterComponent],
  templateUrl: './tolcs.html',
  styleUrl: './tolcs.css'
})
export class TolcsComponent {
  categories: ExamCategory[] = [
    {
      id: 'TOLC',
      icon: 'fas fa-university',
      title: 'TOLC',
      subtitle: 'Test Online CISIA',
      description: 'Preparazione completa per i test TOLC richiesti dalle universita italiane. TOLC-I, TOLC-E, TOLC-SU, TOLC-F e altri.',
      color: '#4CAF50'
    },
    {
      id: 'L2_ITALIAN',
      icon: 'fas fa-language',
      title: 'L2 / Italien',
      subtitle: 'Langue italienne',
      description: 'Cours et preparation aux certifications de langue italienne: CILS, CELI, PLIDA, et test de niveau B1/B2.',
      color: '#2196F3'
    },
    {
      id: 'IELTS_TOEFL',
      icon: 'fas fa-globe-americas',
      title: 'IELTS / TOEFL',
      subtitle: 'Tests de langue anglaise',
      description: 'Preparation aux tests d\'anglais internationaux: IELTS Academic, TOEFL iBT, Cambridge et autres certifications.',
      color: '#FF9800'
    },
    {
      id: 'AGENT_FOLLOWUP',
      icon: 'fas fa-headset',
      title: 'Suivi Agent',
      subtitle: 'Accompagnement personnalise',
      description: 'Demandez un suivi personnalise avec un agent VisApp pour votre preparation aux examens et votre parcours academique.',
      color: '#9C27B0'
    }
  ];

  selectedCategory: string = '';

  // Formulaire
  form = {
    fullName: '',
    email: '',
    whatsappNumber: '',
    countryOfResidence: '',
    examType: '',
    examTitle: '',
    message: ''
  };

  isSubmitting = false;
  submitSuccess = false;
  submitError = '';

  constructor(private http: HttpClient) {}

  selectCategory(catId: string) {
    this.selectedCategory = catId;
    this.form.examType = catId;

    // Scroll au formulaire
    setTimeout(() => {
      const formEl = document.getElementById('assistance-form');
      if (formEl) {
        formEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    }, 100);
  }

  getExamTypeLabel(type: string): string {
    switch (type) {
      case 'TOLC':            return 'TOLC (Test Online CISIA)';
      case 'L2_ITALIAN':      return 'L2 / Langue Italienne';
      case 'IELTS_TOEFL':     return 'IELTS / TOEFL';
      case 'AGENT_FOLLOWUP':  return 'Suivi Agent';
      default:                return type;
    }
  }

  isFormValid(): boolean {
    return this.form.fullName.trim() !== '' &&
           this.form.email.trim() !== '' &&
           this.form.whatsappNumber.trim() !== '' &&
           this.form.countryOfResidence.trim() !== '' &&
           this.form.examType.trim() !== '' &&
           this.form.examTitle.trim() !== '';
  }

  submitForm() {
    if (!this.isFormValid() || this.isSubmitting) return;

    this.isSubmitting = true;
    this.submitError = '';
    this.submitSuccess = false;

    this.http.post<any>(`${environment.apiUrl}/exam-assistance/submit`, this.form)
      .subscribe({
        next: () => {
          this.submitSuccess = true;
          this.isSubmitting = false;
          this.resetForm();
        },
        error: (err) => {
          this.isSubmitting = false;
          if (err.error?.errors) {
            this.submitError = err.error.errors.join('. ');
          } else {
            this.submitError = 'Une erreur est survenue. Veuillez reessayer.';
          }
        }
      });
  }

  resetForm() {
    this.form = {
      fullName: '',
      email: '',
      whatsappNumber: '',
      countryOfResidence: '',
      examType: '',
      examTitle: '',
      message: ''
    };
    this.selectedCategory = '';
  }
}
