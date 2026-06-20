import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router }                    from '@angular/router';
import { HttpClient }                from '@angular/common/http';
import { ActivatedRoute }            from '@angular/router';
import { LoginComponent }            from './login';
import { AuthService }               from '../../../services/auth.service';
import { of, throwError }            from 'rxjs';
import { CommonModule }              from '@angular/common';
import { FormsModule }               from '@angular/forms';
import { RouterModule }              from '@angular/router';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture:   ComponentFixture<LoginComponent>;
  let authSpy:   jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;
  let httpSpy:   jasmine.SpyObj<HttpClient>;

  beforeEach(async () => {
    authSpy   = jasmine.createSpyObj('AuthService', [
      'isAuthenticated', 'getCurrentUserValue', 'isStudent', 'isAdmin',
      'isAgent', 'isParent', 'isGuarantor', 'login', 'loginAgent', 'logout',
      'refreshUser'
    ], { currentUser$: of(null) });
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    httpSpy   = jasmine.createSpyObj('HttpClient', ['get']);

    authSpy.isAuthenticated.and.returnValue(false);
    authSpy.getCurrentUserValue.and.returnValue(null);

    await TestBed.configureTestingModule({
      imports: [LoginComponent, CommonModule, FormsModule],
      providers: [
        { provide: AuthService,    useValue: authSpy },
        { provide: Router,         useValue: routerSpy },
        { provide: HttpClient,     useValue: httpSpy },
        { provide: ActivatedRoute, useValue: { queryParams: of({}) } }
      ]
    }).compileComponents();

    fixture   = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  // ─── Formulaire vide ────────────────────────────────────────────────────
  it('devrait afficher une erreur si email ou mot de passe vide', () => {
    component.loginData.email    = '';
    component.loginData.password = '';
    component.onSubmit();
    expect(component.error).toBeTruthy();
    expect(authSpy.login).not.toHaveBeenCalled();
  });

  // ─── Login réussi (non-agent) ────────────────────────────────────────────
  it('devrait appeler authService.login() avec des identifiants valides', () => {
    const mockResp = { token: 'jwt-123' };
    authSpy.login.and.returnValue(of(mockResp));
    authSpy.isStudent.and.returnValue(false);
    authSpy.isAdmin.and.returnValue(true);

    component.loginData.email    = 'admin@test.com';
    component.loginData.password = 'Password@1';
    component.isAgentDetected    = false;
    component.onSubmit();

    expect(authSpy.login).toHaveBeenCalledOnceWith({
      email: 'admin@test.com', password: 'Password@1'
    });
  });

  // ─── Erreur de connexion ─────────────────────────────────────────────────
  it('devrait afficher une erreur sur échec de login', () => {
    authSpy.login.and.returnValue(throwError(() => ({ status: 401 })));

    component.loginData.email    = 'x@x.com';
    component.loginData.password = 'wrongpassword';
    component.isAgentDetected    = false;
    component.onSubmit();

    expect(component.error).toBeTruthy();
    expect(component.isLoading).toBeFalse();
  });

  // ─── Login agent : champ code requis ────────────────────────────────────
  it('devrait exiger le code secret si un agent est détecté', () => {
    component.loginData.email     = 'agent@test.com';
    component.loginData.password  = 'Password@1';
    component.loginData.secretCode = '';
    component.isAgentDetected     = true;
    component.onSubmit();

    expect(component.error).toBeTruthy();
    expect(authSpy.loginAgent).not.toHaveBeenCalled();
  });

  // ─── Login agent valide ──────────────────────────────────────────────────
  it('devrait appeler loginAgent() si agent détecté avec code', () => {
    authSpy.loginAgent.and.returnValue(of({ token: 'jwt-agent' }));
    authSpy.isAgent.and.returnValue(true);

    component.loginData.email      = 'agent@test.com';
    component.loginData.password   = 'Password@1';
    component.loginData.secretCode = 'AGENT-XYZ';
    component.isAgentDetected      = true;
    component.onSubmit();

    expect(authSpy.loginAgent).toHaveBeenCalledOnceWith(
      { email: 'agent@test.com', password: 'Password@1' },
      'AGENT-XYZ'
    );
  });

  // ─── Composant créé ─────────────────────────────────────────────────────
  it('devrait être créé', () => {
    expect(component).toBeTruthy();
  });
});
