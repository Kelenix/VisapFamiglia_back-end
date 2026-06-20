import { Injectable } from '@angular/core';

interface RegistrationState {
  password:       string;
  confirmPassword: string;
  studentEmail?:  string;   // email de l'étudiant à lier (compte parent)
}

@Injectable({ providedIn: 'root' })
export class RegistrationStateService {
  private state: RegistrationState | null = null;

  set(password: string, confirmPassword: string, studentEmail?: string): void {
    this.state = { password, confirmPassword, studentEmail };
  }

  get(): RegistrationState | null {
    return this.state;
  }

  clear(): void {
    this.state = null;
  }
}
