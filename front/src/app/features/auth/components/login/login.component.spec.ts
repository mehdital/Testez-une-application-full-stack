import { HttpClientModule } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { Router } from '@angular/router';
import { expect } from '@jest/globals';
import { of, throwError } from 'rxjs';
import { SessionService } from 'src/app/services/session.service';
import { AuthService } from '../../services/auth.service';

import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let mockAuthService: any;
  let mockSessionService: any;
  let mockRouter: any;

  const mockSessionInfo = {
    token: 'fake-token',
    type: 'Bearer',
    id: 1,
    username: 'yoga@studio.com',
    firstName: 'Admin',
    lastName: 'Admin',
    admin: true
  };

  beforeEach(async () => {
    mockAuthService = { login: jest.fn() };
    mockSessionService = { logIn: jest.fn() };
    mockRouter = { navigate: jest.fn() };

    await TestBed.configureTestingModule({
      declarations: [LoginComponent],
      providers: [
        { provide: AuthService, useValue: mockAuthService },
        { provide: SessionService, useValue: mockSessionService },
        { provide: Router, useValue: mockRouter }
      ],
      imports: [
        BrowserAnimationsModule,
        HttpClientModule,
        MatCardModule,
        MatIconModule,
        MatFormFieldModule,
        MatInputModule,
        ReactiveFormsModule
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  // Login: L'affichage d'erreur en l'absence d'un champ obligatoire
  it('should have form invalid when required fields are empty', () => {
    expect(component.form.valid).toBeFalsy();
  });

  it('should show error when email is empty', () => {
    component.form.patchValue({ email: '', password: 'password123' });
    expect(component.form.valid).toBeFalsy();
    expect(component.form.get('email')?.errors?.['required']).toBeTruthy();
  });

  // Login: La connexion
  it('should login successfully and navigate to sessions', () => {
    mockAuthService.login.mockReturnValue(of(mockSessionInfo));

    component.form.patchValue({ email: 'yoga@studio.com', password: 'test!1234' });
    component.submit();

    expect(mockAuthService.login).toHaveBeenCalled();
    expect(mockSessionService.logIn).toHaveBeenCalledWith(mockSessionInfo);
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/sessions']);
  });

  // Login: La gestion des erreurs en cas de mauvais login/password
  it('should show error on login failure', () => {
    mockAuthService.login.mockReturnValue(throwError(() => new Error('Login failed')));

    component.form.patchValue({ email: 'wrong@email.com', password: 'wrongpassword' });
    component.submit();

    expect(component.onError).toBeTruthy();
  });

  it('should display error message when onError is true', () => {
    component.onError = true;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('An error occurred');
  });
});
