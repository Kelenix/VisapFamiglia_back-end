import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface Country {
  id: number;
  code: string;
  name: string;
  region: string;
}

export interface EducationLevel {
  id: number;
  code: string;
  name: string;
  description: string;
  levelOrder: number;
}

export interface LanguageCertificateType {
  id: number;
  code: string;
  name: string;
  language: string;
  description: string;
  availableLevels: string;
}

@Injectable({
  providedIn: 'root'
})
export class ReferenceDataService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) { }

  /**
   * Récupère tous les pays depuis la base de données
   */
  getCountries(): Observable<Country[]> {
    const url = `${this.apiUrl}/reference/countries`;
    console.log('Tentative de chargement des pays depuis:', url);
    console.log('API URL configurée:', this.apiUrl);
    
    return this.http.get<Country[]>(url).pipe(
      catchError(error => {
        console.error('Erreur lors du chargement des pays:', error);
        console.error('URL tentée:', url);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('Error details:', error);
        throw new Error('Impossible de charger les pays depuis la base de données');
      })
    );
  }

  /**
   * Récupère tous les niveaux d'études depuis la base de données
   */
  getEducationLevels(): Observable<EducationLevel[]> {
    const url = `${this.apiUrl}/reference/education-levels`;
    console.log('Tentative de chargement des niveaux d\'études depuis:', url);
    console.log('API URL configurée:', this.apiUrl);
    
    return this.http.get<EducationLevel[]>(url).pipe(
      catchError(error => {
        console.error('Erreur lors du chargement des niveaux d\'études:', error);
        console.error('URL tentée:', url);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('Error details:', error);
        throw new Error('Impossible de charger les niveaux d\'études depuis la base de données');
      })
    );
  }

  /**
   * Récupère les types de certificats de langue depuis la base de données
   */
  getLanguageCertificateTypes(): Observable<LanguageCertificateType[]> {
    const url = `${this.apiUrl}/reference/language-certificates`;
    console.log('Tentative de chargement des types de certificats depuis:', url);
    console.log('API URL configurée:', this.apiUrl);
    
    return this.http.get<LanguageCertificateType[]>(url).pipe(
      catchError(error => {
        console.error('Erreur lors du chargement des types de certificats:', error);
        console.error('URL tentée:', url);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('Error details:', error);
        throw new Error('Impossible de charger les types de certificats depuis la base de données');
      })
    );
  }


  /**
   * Récupère les niveaux de langue depuis les types de certificats
   */
  getLanguageLevels(): Observable<any[]> {
    const url = `${this.apiUrl}/reference/language-certificates`;
    console.log('Tentative de chargement des niveaux de langue depuis les types de certificats:', url);
    console.log('API URL configurée:', this.apiUrl);
    
    return this.http.get<LanguageCertificateType[]>(url).pipe(
      map(certificates => {
        // Extraire tous les niveaux de langue uniques depuis les certificats
        const allLevels = new Set<string>();
        certificates.forEach(cert => {
          if (cert.availableLevels) {
            // Parser les niveaux disponibles (ex: "A1,A2,B1,B2,C1,C2")
            const levels = cert.availableLevels.split(',').map(level => level.trim());
            levels.forEach(level => allLevels.add(level));
          }
        });
        
        // Convertir en format standardisé
        const languageLevels = Array.from(allLevels).map(level => ({
          code: level,
          name: this.getLevelName(level),
          description: this.getLevelDescription(level)
        }));
        
        console.log('Niveaux de langue extraits depuis les certificats:', languageLevels);
        return languageLevels;
      }),
      catchError(error => {
        console.error('Erreur lors du chargement des niveaux de langue:', error);
        console.error('URL tentée:', url);
        console.error('Status:', error.status);
        console.error('Message:', error.message);
        console.error('Error details:', error);
        throw new Error('Impossible de charger les niveaux de langue depuis la base de données');
      })
    );
  }

  /**
   * Retourne le nom d'un niveau de langue
   */
  private getLevelName(code: string): string {
    const levelNames: { [key: string]: string } = {
      'A1': 'Débutant',
      'A2': 'Élémentaire', 
      'B1': 'Intermédiaire',
      'B2': 'Intermédiaire avancé',
      'C1': 'Avancé',
      'C2': 'Maîtrise'
    };
    return levelNames[code] || code;
  }

  /**
   * Retourne la description d'un niveau de langue
   */
  private getLevelDescription(code: string): string {
    const levelDescriptions: { [key: string]: string } = {
      'A1': 'Niveau débutant - Peut comprendre et utiliser des expressions familières',
      'A2': 'Niveau élémentaire - Peut comprendre des phrases et expressions fréquemment utilisées',
      'B1': 'Niveau intermédiaire - Peut comprendre les points principaux d\'un discours clair',
      'B2': 'Niveau intermédiaire avancé - Peut comprendre le contenu essentiel de sujets concrets',
      'C1': 'Niveau avancé - Peut comprendre une grande gamme de textes longs et exigeants',
      'C2': 'Niveau maîtrise - Peut comprendre pratiquement tout ce qu\'il/elle lit ou entend'
    };
    return levelDescriptions[code] || '';
  }

  /**
   * Récupère les types de relations depuis la base de données
   */
  getRelationshipTypes(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/api/reference/relationship-types`).pipe(
      catchError(error => {
        console.error('Erreur lors du chargement des types de relations:', error);
        throw new Error('Impossible de charger les types de relations depuis la base de données');
      })
    );
  }
}
