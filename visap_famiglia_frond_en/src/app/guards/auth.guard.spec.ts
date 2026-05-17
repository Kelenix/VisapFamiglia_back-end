import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { AuthGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';
import { of, throwError } from 'rxjs';

describe('AuthGuard', () => {
  let guard: AuthGuard;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(() => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['refreshUser', 'isAuthenticated']);
    routerSpy     = jasmine.createSpyObj('Router', ['navigate']);

    TestBed.configureTestingModule({
      providers: [
        AuthGuard,
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router,      useValue: routerSpy }
      ]
    });
    guard = TestBed.inject(AuthGuard);
  });

  it('devrait retourner true si l\'utilisateur est authentifié', (done) => {
    authServiceSpy.isAuthenticated.and.returnValue(true);

    const result = guard.canActivate(
      { url: '/dashboard' } as any,
      { url: '/dashboard' } as any
    );

    // AuthGuard retourne of(true) directement si isAuthenticated()
    (result as any).subscribe((val: boolean) => {
      expect(val).toBeTrue();
      expect(routerSpy.navigate).not.toHaveBeenCalled();
      done();
    });
  });

  it('devrait rediriger vers /login si non authentifié', (done) => {
    authServiceSpy.isAuthenticated.and.returnValue(false);

    const result = guard.canActivate(
      { url: '/dashboard' } as any,
      { url: '/dashboard' } as any
    );

    (result as any).subscribe((val: boolean) => {
      expect(val).toBeFalse();
      expect(routerSpy.navigate).toHaveBeenCalledWith(
        ['/login'], jasmine.objectContaining({ queryParams: jasmine.any(Object) })
      );
      done();
    });
  });
});
