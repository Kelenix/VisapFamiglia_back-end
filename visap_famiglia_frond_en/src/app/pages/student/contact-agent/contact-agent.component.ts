import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Location, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DossierService } from '../../../services/dossier.service';

export type ContactType = 'EMAIL' | 'PHONE' | 'CHAT' | 'TICKET';

@Component({
  selector: 'app-contact-agent',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './contact-agent.component.html',
  styleUrls: ['./contact-agent.component.css']
})
export class ContactAgentComponent implements OnInit {

  dossierId: string | null = null;

  form = {
    subject: '',
    message: '',
    preferredContactType: 'EMAIL' as ContactType
  };

  isSubmitting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;
  requestId: string | null = null;

  contactTypes: { value: ContactType; label: string }[] = [
    { value: 'EMAIL',  label: 'Réponse par email' },
    { value: 'PHONE',  label: 'Appel téléphonique' },
    { value: 'CHAT',   label: 'Chat en ligne' },
    { value: 'TICKET', label: 'Ticket de support' }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private location: Location,
    private dossierService: DossierService
  ) {}

  ngOnInit() {
    this.dossierId = this.route.snapshot.paramMap.get('dossierId');
  }

  submit() {
    if (this.isSubmitting || !this.dossierId) return;
    if (!this.form.subject.trim() || !this.form.message.trim()) return;

    this.isSubmitting = true;
    this.errorMessage = null;
    this.successMessage = null;

    this.dossierService.contactAgent(this.dossierId, this.form).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.requestId = response.requestId;
        this.successMessage = response.message ||
          'Votre demande de contact a été enregistrée. Un agent vous contactera dans les plus brefs délais.';
      },
      error: (err) => {
        this.isSubmitting = false;
        this.errorMessage = err?.error?.message || err?.error?.error ||
          'Une erreur est survenue lors de l\'envoi de votre demande.';
      }
    });
  }

  retry() {
    this.errorMessage = null;
    this.successMessage = null;
    this.requestId = null;
  }

  goBack() {
    this.location.back();
  }

  goToDossier() {
    this.router.navigate(['/student/dossier']);
  }
}
