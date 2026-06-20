import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface UserPreferences {
  emailNotifications: boolean;
  smsNotifications: boolean;
  pushNotifications: boolean;
  theme: string;
  language: string;
}

@Injectable({
  providedIn: 'root'
})
export class PreferencesService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  /** Récupère les préférences de l'utilisateur connecté. */
  getMyPreferences(): Observable<UserPreferences> {
    return this.http.get<UserPreferences>(`${this.apiUrl}/users/me/preferences`);
  }

  /** Met à jour (partiellement) les préférences de l'utilisateur connecté. */
  updateMyPreferences(prefs: Partial<UserPreferences>): Observable<UserPreferences> {
    return this.http.put<UserPreferences>(`${this.apiUrl}/users/me/preferences`, prefs);
  }
}
