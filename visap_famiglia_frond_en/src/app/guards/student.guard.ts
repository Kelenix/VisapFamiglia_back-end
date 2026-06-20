import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { OnboardingService } from '../services/onboarding.service';
import { Observable, of } from 'rxjs';
import { map, catchError, switchMap, take } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class StudentGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private onboardingService: OnboardingService,
    private router: Router
  ) {}

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): Observable<boolean> {

    // 1. Attendre que la session soit restaurée (tryRestoreSession terminé)
    //    avant toute vérification. Évite le flash du formulaire de login
    //    lorsque l'utilisateur rafraîchit la page.
    return this.authService.sessionReady$.pipe(
      take(1),
      switchMap(() => {
        // 2. Vérifier que l'utilisateur est authentifié
        if (!this.authService.isAuthenticated()) {
          this.router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
          return of(false);
        }

        // 3. Rafraîchir le profil et vérifier le rôle étudiant
        return this.authService.refreshUser().pipe(
          switchMap(user => {
            if (!this.authService.isStudent()) {
              this.router.navigate(['/login'], {
                queryParams: {
                  returnUrl: state.url,
                  error: 'Accès refusé. Vous devez être un étudiant pour accéder à cette page.'
                }
              });
              return of(false);
            }

            // 4. La route /onboarding est toujours accessible pour un étudiant authentifié
            if (state.url.startsWith('/onboarding')) {
              return of(true);
            }

            // 5. Pour toutes les autres routes étudiantes, vérifier que le B2 est validé
            return this.onboardingService.checkDashboardAccess().pipe(
              map(access => {
                if (access.canAccessDashboard) {
                  return true;
                }
                // B2 non validé → redirection vers l'onboarding
                this.router.navigate(['/onboarding'], {
                  queryParams: {
                    blocked: 'true',
                    message: access.message || 'Votre diplôme B2 doit être validé pour accéder à cet espace.'
                  }
                });
                return false;
              }),
              catchError(() => {
                // En cas d'erreur réseau, renvoyer vers l'onboarding par précaution
                this.router.navigate(['/onboarding']);
                return of(false);
              })
            );
          }),
          catchError(error => {
            this.router.navigate(['/login'], {
              queryParams: {
                returnUrl: state.url,
                error: 'Erreur lors du chargement du profil utilisateur.'
              }
            });
            return of(false);
          })
        );
      })
    );
  }
}
