import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { AdminGuard } from './admin.guard';
import { AuthService } from '../services/auth.service';
import { of, throwError } from 'rxjs';

describe('AdminGuard', () => {
  let guard: AdminGuard;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(() => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['refreshUser', 'isAdmin']);
    routerSpy      = jasmine.createSpyObj('Router', ['navigate']);

    TestBed.configureTestingModule({
      providers: [
        AdminGuard,
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router,      useValue: routerSpy }
      ]
    });
    guard = TestBed.inject(AdminGuard);
  });

  it('devrait autoriser l\'accès si l\'utilisateur est admin', (done) => {
    const adminUser = { id: '1', roles: ['ROLE_ADMIN'], email: 'admin@test.com' } as any;
    authServiceSpy.refreshUser.and.returnValue(of(adminUser));
    authServiceSpy.isAdmin.and.returnValue(true);

    guard.canActivate().subscribe(val => {
      expect(val).toBeTrue();
      expect(routerSpy.navigate).not.toHaveBeenCalled();
      done();
    });
  });

  it('devrait rediriger vers / si l\'utilisateur n\'est pas admin', (done) => {
    const student = { id: '2', roles: ['ROLE_ETUDIANT'], email: 'student@test.com' } as any;
    authServiceSpy.refreshUser.and.returnValue(of(student));
    authServiceSpy.isAdmin.and.returnValue(false);

    guard.canActivate().subscribe(val => {
      expect(val).toBeFalse();
      expect(routerSpy.navigate).toHaveBeenCalledWith(['/']);
      done();
    });
  });

  it('devrait rediriger vers /login si l\'API renvoie une erreur', (done) => {
    authServiceSpy.refreshUser.and.returnValue(throwError(() => new Error('401')));

    guard.canActivate().subscribe(val => {
      expect(val).toBeFalse();
      expect(routerSpy.navigate).toHaveBeenCalledWith(['/login']);
      done();
    });
  });
});
