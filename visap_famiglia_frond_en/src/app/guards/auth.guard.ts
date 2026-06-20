import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Observable, of } from 'rxjs';
import { map, take } from 'rxjs/operators';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Observable<boolean> {
    // Cas 1 : l'utilisateur est déjà en mémoire → accès immédiat
    if (this.authService.isAuthenticated()) {
      return of(true);
    }

    // Cas 2 : attendre que tryRestoreSession() ait fini (succès ou échec)
    // avant de décider. sessionReady$ est un ReplaySubject(1) — si la
    // restauration est déjà terminée, il émet immédiatement.
    return this.authService.sessionReady$.pipe(
      take(1),
      map(() => {
        if (this.authService.isAuthenticated()) {
          return true;
        }
        this.router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
        return false;
      })
    );
  }
}
