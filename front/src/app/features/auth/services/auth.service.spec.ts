import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';

import { AuthService } from './auth.service';

describe('AuthService', () => {
    let service: AuthService;
    let httpMock: HttpTestingController;

    const mockLoginRequest = {
        email: 'test@test.com',
        password: 'password123'
    };

    const mockRegisterRequest = {
        email: 'test@test.com',
        firstName: 'John',
        lastName: 'Doe',
        password: 'password123'
    };

    const mockSessionInfo = {
        token: 'fake-token',
        type: 'Bearer',
        id: 1,
        username: 'test@test.com',
        firstName: 'John',
        lastName: 'Doe',
        admin: false
    };

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [HttpClientTestingModule],
            providers: [AuthService]
        });
        service = TestBed.inject(AuthService);
        httpMock = TestBed.inject(HttpTestingController);
    });

    afterEach(() => {
        httpMock.verify();
    });

    it('should be created', () => {
        expect(service).toBeTruthy();
    });

    // connexion
    it('should login user', () => {
        service.login(mockLoginRequest).subscribe(response => {
            expect(response).toEqual(mockSessionInfo);
        });

        const req = httpMock.expectOne('api/auth/login');
        expect(req.request.method).toBe('POST');
        req.flush(mockSessionInfo);
    });

    // création de compte
    it('should register user', () => {
        service.register(mockRegisterRequest).subscribe();

        const req = httpMock.expectOne('api/auth/register');
        expect(req.request.method).toBe('POST');
        req.flush(null);
    });
});
