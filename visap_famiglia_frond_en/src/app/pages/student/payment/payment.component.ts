import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { DialogService } from '../../../services/dialog.service';

interface PaymentMethod {
  id: string;
  name: string;
  description: string;
  icon: string;
  available: boolean;
}

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css']
})
export class PaymentComponent implements OnInit {
  
  selectedPack: any = null;
  dossierId: string | null = null;
  selectedPaymentMethod: string = '';

  paymentMethods: PaymentMethod[] = [
    {
      id: 'orange-money',
      name: 'Orange Money',
      description: 'Paiement via Orange Money (Cameroun)',
      icon: 'fas fa-mobile-alt',
      available: true
    },
    {
      id: 'stripe',
      name: 'Carte Bancaire',
      description: 'Bientôt disponible',
      icon: 'fas fa-credit-card',
      available: false
    },
    {
      id: 'iban',
      name: 'Virement IBAN',
      description: 'Bientôt disponible',
      icon: 'fas fa-university',
      available: false
    }
  ];

  // Mock data pour les packs (en réalité, cela viendrait du backend)
  packs = {
    'premium-basic': {
      name: 'VisApp Premium',
      price: 25000,
      currency: 'FCFA',
      euroPrice: 40
    },
    'premium-silver': {
      name: 'VisApp Premium (Silver)',
      price: 100000,
      currency: 'FCFA',
      euroPrice: 160
    },
    'premium-gold': {
      name: 'VisApp Premium (Gold)',
      price: 250000,
      currency: 'FCFA',
      euroPrice: 400
    },
    'premium-platinum': {
      name: 'VisApp Pro (Platinum)',
      price: 500000,
      currency: 'FCFA',
      euroPrice: 800
    },
    'premium-diamond': {
      name: 'VisApp Pro (Diamond)',
      price: 1000000,
      currency: 'FCFA',
      euroPrice: 1600
    },
    'premium-diamond-plus': {
      name: 'VisApp Premium (Diamond♦)+',
      price: 1500000,
      currency: 'FCFA',
      euroPrice: 2400
    },
    'premium-diamond-max': {
      name: 'VisApp Premium (Diamond♦) Max',
      price: 2000000,
      currency: 'FCFA',
      euroPrice: 3200
    }
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dialogService: DialogService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const packId = params['packId'];
      this.dossierId = params['dossierId'] ? params['dossierId'] : null;
      
      if (packId && this.packs[packId as keyof typeof this.packs]) {
        this.selectedPack = this.packs[packId as keyof typeof this.packs];
      }
    });
  }

  selectPaymentMethod(methodId: string): void {
    this.selectedPaymentMethod = methodId;
  }

  proceedToPayment(): void {
    if (!this.selectedPack || !this.selectedPaymentMethod) return;

    if (this.selectedPaymentMethod === 'orange-money') {
      // Paiement manuel Orange Money : l'utilisateur a suivi les instructions
      // (envoi du reçu sur WhatsApp). On l'informe que la confirmation est en attente.
      this.dialogService.showConfirm({
        title: 'Paiement Orange Money',
        message: 'Avez-vous bien envoyé le reçu de paiement au +237 653 596 474 via WhatsApp ?\n\n' +
                 'Votre abonnement sera activé dans les 24h après confirmation par notre équipe.',
        confirmText: 'Oui, j\'ai envoyé le reçu',
        cancelText: 'Non, pas encore',
        type: 'info'
      }).then((result) => {
        if (result.confirmed) {
          this.router.navigate(['/student/dashboard']);
        }
      });
    } else {
      // Stripe / IBAN non encore disponibles
      this.dialogService.showConfirm({
        title: 'Bientôt disponible',
        message: 'Cette méthode de paiement n\'est pas encore disponible.\n\n' +
                 'Veuillez utiliser Orange Money ou contacter notre support.',
        confirmText: 'Compris',
        cancelText: '',
        type: 'info'
      });
    }
  }

  goBack(): void {
    if (this.dossierId) {
      this.router.navigate(['/student/contact-agent', this.dossierId]);
    } else {
      this.router.navigate(['/student/dashboard']);
    }
  }

  formatPrice(price: number, currency: string): string {
    return new Intl.NumberFormat('fr-FR').format(price) + ' ' + currency;
  }
}
