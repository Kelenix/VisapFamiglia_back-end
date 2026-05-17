import { Injectable } from '@angular/core';

export interface PremiumServiceData {
  id: string;
  name: string;
  description: string;
  price: string;
  priceValue: number;
  currency: string;
  stripeLink: string;
  features: string[];
  icon: string;
  color: string;
  popular?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class PremiumService {
  
  private readonly premiumServices: PremiumServiceData[] = [
    {
      id: 'premium-base',
      name: 'VisApp Premium',
      description: 'Pack de base avec assistance complète',
      price: '25 000 FCFA',
      priceValue: 25000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/6oUcN68YY59UfOT6Mm2cg0f',
      features: [
        'Accès au canal Premium Telegram/WhatsApp',
        'Préparation aux entretiens',
        'Assistance à la composition du dossier visa',
        'Aide à la préinscription universitaire',
        'Accès à la communauté',
        'Conseils personnalisés',
        'Accès aux Meet privés hebdomadaires',
        'Rappels de délais'
      ],
      icon: 'star',
      color: 'purple',
      popular: true
    },
    {
      id: 'premium-silver',
      name: 'VisApp Premium (Silver)',
      description: 'Pack Silver avec avantages supplémentaires',
      price: '100 000 FCFA',
      priceValue: 100000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/5kQ28sa3259Uauz0nY2cg09',
      features: [
        'Toutes les fonctionnalités du pack de base',
        'Accès prioritaire aux agents',
        'Support email dédié',
        'Révision personnalisée du dossier',
        'Webinaires exclusifs'
      ],
      icon: 'shield',
      color: 'gray'
    },
    {
      id: 'premium-gold',
      name: 'VisApp Premium (Gold)',
      description: 'Pack Gold avec agent dédié',
      price: '250 000 FCFA',
      priceValue: 250000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/aFacN66QQgSC5af4Ee2cg0a',
      features: [
        'Toutes les fonctionnalités Silver',
        'Accès direct à un agent dédié',
        'Révision complète du dossier',
        'Accompagnement personnalisé',
        'Accès aux ressources exclusives'
      ],
      icon: 'crown',
      color: 'gold'
    },
    {
      id: 'pro-platinum',
      name: 'VisApp Pro (Platinum)',
      description: 'Pack Platinum avec agent personnel',
      price: '500 000 FCFA',
      priceValue: 500000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/8x2eVe3EE31MeKPb2C2cg0b',
      features: [
        'Toutes les fonctionnalités Gold',
        'Agent personnel dédié 24/7',
        'Accompagnement complet du processus',
        'Accès aux événements exclusifs',
        'Support prioritaire absolu'
      ],
      icon: 'diamond',
      color: 'teal'
    },
    {
      id: 'pro-diamond',
      name: 'VisApp Pro (Diamond)',
      description: 'Pack Diamond avec service VIP',
      price: '1 000 000 FCFA',
      priceValue: 1000000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/5kQfZi0ssauebyD6Mm2cg0c',
      features: [
        'Toutes les fonctionnalités Platinum',
        'Accompagnement VIP complet',
        'Accès aux services premium',
        'Support exclusif et personnalisé',
        'Avantages exclusifs réservés'
      ],
      icon: 'diamond',
      color: 'green'
    },
    {
      id: 'premium-diamond-plus',
      name: 'VisApp Premium (Diamond+)',
      description: 'Pack Diamond+ avec service ultra-VIP',
      price: '1 500 000 FCFA',
      priceValue: 1500000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/00w6oI2AAdGq5af9Yy2cg0d',
      features: [
        'Toutes les fonctionnalités Diamond',
        'Service VIP exclusif',
        'Accompagnement sur mesure',
        'Avantages uniques',
        'Support ultra-prioritaire'
      ],
      icon: 'crown',
      color: 'red'
    },
    {
      id: 'premium-diamond-max',
      name: 'VisApp Premium (Diamond+) Max',
      description: 'Pack Diamond Max - Le plus exclusif',
      price: '2 000 000 FCFA',
      priceValue: 2000000,
      currency: 'FCFA',
      stripeLink: 'https://buy.stripe.com/fZu3cweji8m65afeeO2cg0e',
      features: [
        'Toutes les fonctionnalités Diamond+',
        'Service ultra-VIP exclusif',
        'Accompagnement personnalisé maximum',
        'Avantages exceptionnels',
        'Support prioritaire absolu'
      ],
      icon: 'trophy',
      color: 'black'
    }
  ];

  constructor() {}

  /**
   * Récupère tous les services premium
   */
  getAllServices(): PremiumServiceData[] {
    return this.premiumServices;
  }

  /**
   * Récupère un service premium par son ID
   */
  getServiceById(id: string): PremiumServiceData | undefined {
    return this.premiumServices.find(service => service.id === id);
  }

  /**
   * Récupère le lien de paiement sécurisé pour un service
   */
  getPaymentLink(serviceId: string): string | null {
    const service = this.getServiceById(serviceId);
    return service ? service.stripeLink : null;
  }

  /**
   * Vérifie si un service existe
   */
  serviceExists(serviceId: string): boolean {
    return this.premiumServices.some(service => service.id === serviceId);
  }

  /**
   * Récupère les services populaires
   */
  getPopularServices(): PremiumServiceData[] {
    return this.premiumServices.filter(service => service.popular);
  }

  /**
   * Récupère les services par gamme de prix
   */
  getServicesByPriceRange(min: number, max: number): PremiumServiceData[] {
    return this.premiumServices.filter(service => 
      service.priceValue >= min && service.priceValue <= max
    );
  }

  /**
   * Redirige vers le lien de paiement Stripe de manière sécurisée
   */
  redirectToPayment(serviceId: string): void {
    const paymentLink = this.getPaymentLink(serviceId);
    
    if (!paymentLink) {
      console.error('Lien de paiement non trouvé pour le service:', serviceId);
      return;
    }

    // Vérification de sécurité : s'assurer que c'est bien un lien Stripe
    if (!this.isValidStripeLink(paymentLink)) {
      console.error('Lien de paiement non sécurisé:', paymentLink);
      return;
    }

    // Ouvrir le lien dans un nouvel onglet pour la sécurité
    window.open(paymentLink, '_blank', 'noopener,noreferrer');
  }

  /**
   * Valide qu'un lien est bien un lien Stripe sécurisé
   */
  private isValidStripeLink(link: string): boolean {
    try {
      const url = new URL(link);
      return url.hostname === 'buy.stripe.com' && 
             url.protocol === 'https:' &&
             link.includes('stripe.com');
    } catch {
      return false;
    }
  }

  /**
   * Récupère les services triés par prix
   */
  getServicesSortedByPrice(ascending: boolean = true): PremiumServiceData[] {
    return [...this.premiumServices].sort((a, b) => 
      ascending ? a.priceValue - b.priceValue : b.priceValue - a.priceValue
    );
  }
}
