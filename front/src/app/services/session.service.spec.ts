import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';

import { SessionService } from './session.service';
import { SessionInformation } from '../interfaces/sessionInformation.interface';

describe('SessionService', () => {
  let service: SessionService;

  const mockSessionInfo: SessionInformation = {
    token: 'fake-token',
    type: 'Bearer',
    id: 1,
    username: 'test@test.com',
    firstName: 'John',
    lastName: 'Doe',
    admin: false
  };

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SessionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('logIn', () => {
    it('should log user in and set session information', () => {
      service.logIn(mockSessionInfo);
      expect(service.isLogged).toBeTruthy();
      expect(service.sessionInformation).toEqual(mockSessionInfo);
    });
  });

  describe('logOut', () => {
    it('should log user out and clear session information', () => {
      service.logIn(mockSessionInfo);
      service.logOut();
      expect(service.isLogged).toBeFalsy();
      expect(service.sessionInformation).toBeUndefined();
    });
  });
});


