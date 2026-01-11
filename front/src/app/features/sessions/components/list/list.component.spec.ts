import { HttpClientModule } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterTestingModule } from '@angular/router/testing';
import { expect } from '@jest/globals';
import { of } from 'rxjs';
import { SessionService } from 'src/app/services/session.service';
import { SessionApiService } from '../../services/session-api.service';

import { ListComponent } from './list.component';

describe('ListComponent', () => {
  let component: ListComponent;
  let fixture: ComponentFixture<ListComponent>;

  const mockSessions = [
    { id: 1, name: 'Yoga Session 1', description: 'A relaxing yoga session', date: new Date('2024-01-15'), teacher_id: 1, users: [] },
    { id: 2, name: 'Yoga Session 2', description: 'An energizing yoga session', date: new Date('2024-01-20'), teacher_id: 2, users: [] }
  ];

  const mockSessionApiService = { all: jest.fn().mockReturnValue(of(mockSessions)) };

  beforeEach(async () => {
    const mockSessionService = {
      sessionInformation: { admin: true, id: 1 }
    };

    await TestBed.configureTestingModule({
      declarations: [ListComponent],
      imports: [HttpClientModule, MatCardModule, MatIconModule, RouterTestingModule],
      providers: [
        { provide: SessionService, useValue: mockSessionService },
        { provide: SessionApiService, useValue: mockSessionApiService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  // Sessions: Affichage de la liste des sessions
  it('should display session list', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Yoga Session 1');
    expect(compiled.textContent).toContain('Yoga Session 2');
  });

  // Sessions: L'apparition des boutons Create et Detail si l'utilisateur connecté est un admin
  it('should display Create button for admin', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    const createButton = compiled.querySelector('button[routerLink="create"]');
    expect(createButton).toBeTruthy();
    expect(createButton?.textContent).toContain('Create');
  });

  it('should display Detail button for each session', () => {
    const compiled = fixture.nativeElement as HTMLElement;
    const detailButtons = compiled.querySelectorAll('button[ng-reflect-router-link*="detail"]');
    expect(detailButtons.length).toBe(2);
  });
});


