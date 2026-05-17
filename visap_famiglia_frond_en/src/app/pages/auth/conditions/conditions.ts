import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, ActivatedRoute } from '@angular/router';
import { BackButton } from '../../../components/ui/back-button/back-button';

interface ConditionItem {
  text: string;
  iconClass: string;
}

interface DocumentItem {
  text: string;
  iconClass: string;
}

interface AccountConditionsData {
  title: string;
  iconClass: string;
  purpose: string;
  conditions: ConditionItem[];
  documents: DocumentItem[];
}

@Component({
  selector: 'app-conditions',
  imports: [CommonModule, RouterModule, BackButton],
  templateUrl: './conditions.html',
  styleUrl: './conditions.css'
})
export class ConditionsComponent implements OnInit {
  selectedAccountType: string = '';
  currentAccountData: AccountConditionsData | null = null;
  
  // Données du formulaire d'inscription
  formData: any = {};

  // Données pour tous les types de compte
  private allAccountConditions: { [key: string]: AccountConditionsData } = {
    'ÉTUDIANT(E)': {
      title: 'ÉTUDIANT(E)',
      iconClass: 'fas fa-graduation-cap',
      purpose: 'Pour les étudiants qui veulent étudier en Italie',
      conditions: [
        { text: 'Âge minimum recommandé : 18 ans', iconClass: 'fas fa-exclamation' },
        { text: 'Email personnel valide requis', iconClass: 'fas fa-exclamation' },
        { text: 'Numéro de téléphone personnel requis', iconClass: 'fas fa-exclamation' },
        { text: 'Document d\'identité requis (Passeport ou CNI)', iconClass: 'fas fa-exclamation' },
        { text: 'Attestation de naissance requise', iconClass: 'fas fa-exclamation' }
      ],
      documents: [
        { text: 'Passeport/CNI', iconClass: 'fas fa-circle' },
        { text: 'Photo d\'identité', iconClass: 'fas fa-circle' },
        { text: 'Attestation de naissance', iconClass: 'fas fa-circle' },
        { text: 'Derniers diplômes', iconClass: 'fas fa-circle' }
      ]
    },
    'PARENT/TUTEUR': {
      title: 'PARENT/TUTEUR',
      iconClass: 'fas fa-user',
      purpose: 'Pour suivre la procédure de votre enfant',
      conditions: [
        { text: 'Lien de parenté ou tutelle légale prouvé', iconClass: 'fas fa-exclamation' },
        { text: 'Documents financiers requis', iconClass: 'fas fa-exclamation' },
        { text: 'Vérification d\'identité obligatoire', iconClass: 'fas fa-exclamation' },
        { text: 'Justificatif de revenus requis', iconClass: 'fas fa-exclamation' }
      ],
      documents: [
        { text: 'Document prouvant le lien de parenté/tutelle', iconClass: 'fas fa-circle' },
        { text: 'Justificatif de revenus', iconClass: 'fas fa-circle' },
        { text: 'Document d\'identité', iconClass: 'fas fa-circle' }
      ]
    },
    'CONSEILLER/GARANT(E)': {
      title: 'CONSEILLER/GARANT(E)',
      iconClass: 'fas fa-users',
      purpose: 'Pour fournir des garanties financières',
      conditions: [
        { text: 'Résidence en Italie ou au Cameroun requise (autres pays acceptés si Docs Valides)', iconClass: 'fas fa-exclamation' },
        { text: 'Documents financiers requis', iconClass: 'fas fa-exclamation' },
        { text: 'Vérification d\'identité obligatoire', iconClass: 'fas fa-exclamation' },
        { text: 'Justificatif de revenus requis', iconClass: 'fas fa-exclamation' }
      ],
      documents: [
        { text: 'Permis de séjour italien (si vit en Italie) autres pays pris en charge si Docs Ok', iconClass: 'fas fa-circle' },
        { text: 'Justificatif de revenus', iconClass: 'fas fa-circle' },
        { text: 'Contrat de domicile', iconClass: 'fas fa-circle' },
        { text: 'Document d\'identité', iconClass: 'fas fa-circle' }
      ]
    },
    'ÉTABLISSEMENT/STRUCTURE': {
      title: 'ÉTABLISSEMENT/STRUCTURE',
      iconClass: 'fas fa-university',
      purpose: 'Pour les universités, centres linguistiques, etc.',
      conditions: [
        { text: 'Statut légal d\'établissement d\'enseignement ou structure reconnue', iconClass: 'fas fa-exclamation' },
        { text: 'Accréditation officielle requise', iconClass: 'fas fa-exclamation' },
        { text: 'Vérification des informations légales obligatoire', iconClass: 'fas fa-exclamation' }
      ],
      documents: [
        { text: 'Kbis ou équivalent', iconClass: 'fas fa-circle' },
        { text: 'Preuve d\'accréditation', iconClass: 'fas fa-circle' },
        { text: 'Coordonnées du représentant légal', iconClass: 'fas fa-circle' }
      ]
    },
    'ADMINISTRATEUR': {
      title: 'ADMINISTRATEUR',
      iconClass: 'fas fa-shield-alt',
      purpose: 'Gestion complète du système (accès restreint)',
      conditions: [
        { text: 'Code d\'accès administrateur valide requis', iconClass: 'fas fa-exclamation' },
        { text: 'Autorisation du super administrateur requise', iconClass: 'fas fa-exclamation' }
      ],
      documents: [
        { text: 'Code d\'accès fourni', iconClass: 'fas fa-circle' },
        { text: 'Document d\'identité', iconClass: 'fas fa-circle' }
      ]
    }
  };

  constructor(private router: Router, private route: ActivatedRoute) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      if (params['type']) {
        this.selectedAccountType = params['type'];
        this.currentAccountData = this.allAccountConditions[this.selectedAccountType];
        
        // Récupérer les données non-sensibles depuis les queryParams
        // Les mots de passe ne transitent JAMAIS par l'URL
        this.formData = {
          firstName: params['firstName'],
          lastName: params['lastName'],
          email: params['email'],
          phone: params['phone']
        };
        
        console.log('Type de compte reçu:', this.selectedAccountType);
        console.log('Données du formulaire:', this.formData);
      } else {
        // Fallback vers étudiant si aucun type n'est fourni
        this.selectedAccountType = 'ÉTUDIANT(E)';
        this.currentAccountData = this.allAccountConditions[this.selectedAccountType];
      }
    });
  }

  goBack() {
    this.router.navigate(['/register']);
  }

  acceptConditions() {
    // Ne passer que les données non-sensibles — les mots de passe restent dans RegistrationStateService
    this.router.navigate(['/verify-info'], {
      queryParams: {
        accountType: this.selectedAccountType,
        firstName: this.formData.firstName,
        lastName: this.formData.lastName,
        email: this.formData.email,
        phone: this.formData.phone
      }
    });
  }
}
