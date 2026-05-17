import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

export interface SubscriptionPack {
  id: string;
  name: string;
  price: number;
  currency: string;
  features: string[];
  description: string;
  popular?: boolean;
  color: string;
  icon: string;
}

export interface PaymentMethod {
  id: string;
  name: string;
  description: string;
  icon: string;
  available: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class SubscriptionService {

  constructor() { }

  /**
   * Récupère tous les packs d'abonnement disponibles
   */
  getSubscriptionPacks(): Observable<SubscriptionPack[]> {
    const packs: SubscriptionPack[] = [
      {
        id: 'premium-basic',
        name: 'VisApp Premium',
        price: 25000,
        currency: 'FCFA',
        features: [
          'Accès au Canal Premium d\'assistance via Telegram ou WhatsApp',
          'Préparation au Colloquio (l\'entretien à l\'ambassade)',
          'Assistance pour la composition complète de votre dossier visa',
          'Aide à la préinscription universitaire',
          'Accès à la communauté d\'entraide VisApp',
          'Conseils réguliers & orientation personnalisée',
          'Accès à un Meet privé 1x/semaine',
          'Suivi & rappels sur les deadlines importantes'
        ],
        description: 'Pack de base avec assistance complète',
        popular: true,
        color: 'primary',
        icon: 'fas fa-star'
      },
      {
        id: 'premium-silver',
        name: 'VisApp Premium (Silver)',
        price: 100000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités du pack de base',
          'Accès prioritaire aux agents',
          'Support par email dédié',
          'Révision personnalisée de votre dossier',
          'Accès à des webinaires exclusifs'
        ],
        description: 'Pack Silver avec avantages supplémentaires',
        color: 'secondary',
        icon: 'fas fa-medal'
      },
      {
        id: 'premium-gold',
        name: 'VisApp Premium (Gold)',
        price: 250000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités Silver',
          'Accès direct à un agent dédié',
          'Révision complète de votre dossier',
          'Accompagnement personnalisé',
          'Accès à des ressources exclusives'
        ],
        description: 'Pack Gold avec agent dédié',
        color: 'warning',
        icon: 'fas fa-crown'
      },
      {
        id: 'premium-platinum',
        name: 'VisApp Pro (Platinum)',
        price: 500000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités Gold',
          'Agent personnel dédié 24/7',
          'Accompagnement complet du processus',
          'Accès à des événements exclusifs',
          'Support prioritaire absolu'
        ],
        description: 'Pack Platinum avec agent personnel',
        color: 'info',
        icon: 'fas fa-gem'
      },
      {
        id: 'premium-diamond',
        name: 'VisApp Pro (Diamond)',
        price: 1000000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités Platinum',
          'Accompagnement VIP complet',
          'Accès à des services premium',
          'Support exclusif et personnalisé',
          'Avantages exclusifs réservés'
        ],
        description: 'Pack Diamond avec service VIP',
        color: 'success',
        icon: 'fas fa-diamond'
      },
      {
        id: 'premium-diamond-plus',
        name: 'VisApp Premium (Diamond♦)+',
        price: 1500000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités Diamond',
          'Service VIP exclusif',
          'Accompagnement sur mesure',
          'Avantages uniques',
          'Support ultra-prioritaire'
        ],
        description: 'Pack Diamond+ avec service ultra-VIP',
        color: 'danger',
        icon: 'fas fa-crown'
      },
      {
        id: 'premium-diamond-max',
        name: 'VisApp Premium (Diamond♦) Max',
        price: 2000000,
        currency: 'FCFA',
        features: [
          'Toutes les fonctionnalités Diamond+',
          'Service ultra-VIP exclusif',
          'Accompagnement personnalisé maximum',
          'Avantages exceptionnels',
          'Support prioritaire absolu'
        ],
        description: 'Pack Diamond Max - Le plus exclusif',
        color: 'dark',
        icon: 'fas fa-trophy'
      }
    ];

    return of(packs);
  }

  /**
   * Récupère les méthodes de paiement disponibles
   */
  getPaymentMethods(): Observable<PaymentMethod[]> {
    const methods: PaymentMethod[] = [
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
        description: 'Paiement sécurisé par carte bancaire',
        icon: 'fas fa-credit-card',
        available: true
      },
      {
        id: 'iban',
        name: 'Virement IBAN',
        description: 'Virement bancaire vers IBAN',
        icon: 'fas fa-university',
        available: true
      }
    ];

    return of(methods);
  }

  /**
   * Simule le processus de paiement
   */
  processPayment(packId: string, paymentMethod: string, dossierId: string): Observable<{ success: boolean; message: string }> {
    // En réalité, cela ferait un appel API vers le backend
    console.log('Processing payment:', { packId, paymentMethod, dossierId });
    
    // Simulation d'un délai de traitement
    return new Observable(observer => {
      setTimeout(() => {
        observer.next({
          success: true,
          message: 'Paiement traité avec succès ! Votre abonnement sera activé sous 24h.'
        });
        observer.complete();
      }, 2000);
    });
  }

  /**
   * Formate le prix selon la devise
   */
  formatPrice(price: number, currency: string): string {
    return new Intl.NumberFormat('fr-FR').format(price) + ' ' + currency;
  }
}
