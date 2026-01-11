import { HttpClientModule } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { ActivatedRoute, Router } from '@angular/router';
import { expect } from '@jest/globals';
import { of } from 'rxjs';
import { SessionService } from 'src/app/services/session.service';
import { TeacherService } from 'src/app/services/teacher.service';
import { SessionApiService } from '../../services/session-api.service';

import { FormComponent } from './form.component';

describe('FormComponent', () => {
  let component: FormComponent;
  let fixture: ComponentFixture<FormComponent>;
  let mockSessionApiService: any;
  let mockRouter: any;
  let mockSnackBar: any;

  const mockTeachers = [
    { id: 1, firstName: 'John', lastName: 'Doe' },
    { id: 2, firstName: 'Jane', lastName: 'Smith' }
  ];

  const mockSession = {
    id: 1,
    name: 'Yoga Session',
    description: 'A morning yoga session',
    date: '2024-01-15',
    teacher_id: 1,
    users: []
  };

  beforeEach(async () => {
    mockSessionApiService = {
      create: jest.fn().mockReturnValue(of(mockSession)),
      update: jest.fn().mockReturnValue(of(mockSession)),
      detail: jest.fn().mockReturnValue(of(mockSession))
    };

    const mockTeacherService = {
      all: jest.fn().mockReturnValue(of(mockTeachers))
    };

    mockRouter = { navigate: jest.fn(), url: '/sessions/create' };
    mockSnackBar = { open: jest.fn() };

    const mockSessionService = {
      sessionInformation: { admin: true }
    };

    await TestBed.configureTestingModule({
      imports: [
        HttpClientModule,
        MatCardModule,
        MatIconModule,
        MatFormFieldModule,
        MatInputModule,
        ReactiveFormsModule,
        MatSnackBarModule,
        MatSelectModule,
        BrowserAnimationsModule
      ],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        { provide: SessionApiService, useValue: mockSessionApiService },
        { provide: TeacherService, useValue: mockTeacherService },
        { provide: Router, useValue: mockRouter },
        { provide: MatSnackBar, useValue: mockSnackBar },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: { get: () => null } } }
        }
      ],
      declarations: [FormComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(FormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  // Création session: L'affichage d'erreur en l'absence d'un champ obligatoire
  it('should have form invalid when required fields are empty', () => {
    expect(component.sessionForm?.valid).toBeFalsy();
  });

  // Création session: La session est créée
  it('should create session when form is valid', () => {
    component.sessionForm?.patchValue({
      name: 'New Session',
      date: '2024-01-20',
      teacher_id: 1,
      description: 'New session description'
    });
    component.submit();

    expect(mockSessionApiService.create).toHaveBeenCalled();
    expect(mockSnackBar.open).toHaveBeenCalledWith(
      'Session created !',
      'Close',
      { duration: 3000 }
    );
    expect(mockRouter.navigate).toHaveBeenCalledWith(['sessions']);
  });

  // Modification session: same as create but with update mode
  describe('Update mode', () => {
    beforeEach(async () => {
      mockRouter.url = '/sessions/update/1';

      await TestBed.resetTestingModule();

      mockSessionApiService = {
        create: jest.fn().mockReturnValue(of(mockSession)),
        update: jest.fn().mockReturnValue(of(mockSession)),
        detail: jest.fn().mockReturnValue(of(mockSession))
      };

      const mockTeacherService = {
        all: jest.fn().mockReturnValue(of(mockTeachers))
      };

      mockRouter = { navigate: jest.fn(), url: '/sessions/update/1' };
      mockSnackBar = { open: jest.fn() };

      const mockSessionService = {
        sessionInformation: { admin: true }
      };

      await TestBed.configureTestingModule({
        imports: [
          HttpClientModule,
          MatCardModule,
          MatIconModule,
          MatFormFieldModule,
          MatInputModule,
          ReactiveFormsModule,
          MatSnackBarModule,
          MatSelectModule,
          BrowserAnimationsModule
        ],
        providers: [
          { provide: SessionService, useValue: mockSessionService },
          { provide: SessionApiService, useValue: mockSessionApiService },
          { provide: TeacherService, useValue: mockTeacherService },
          { provide: Router, useValue: mockRouter },
          { provide: MatSnackBar, useValue: mockSnackBar },
          {
            provide: ActivatedRoute,
            useValue: { snapshot: { paramMap: { get: () => '1' } } }
          }
        ],
        declarations: [FormComponent]
      }).compileComponents();

      fixture = TestBed.createComponent(FormComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();
    });

    // Modification session: La session est modifiée
    it('should update session when form is submitted in update mode', () => {
      component.sessionForm?.patchValue({
        name: 'Updated Session',
        date: '2024-01-25',
        teacher_id: 2,
        description: 'Updated description'
      });
      component.submit();

      expect(mockSessionApiService.update).toHaveBeenCalled();
      expect(mockSnackBar.open).toHaveBeenCalledWith(
        'Session updated !',
        'Close',
        { duration: 3000 }
      );
    });
  });
});
