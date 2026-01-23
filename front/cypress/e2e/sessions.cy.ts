describe('Sessions spec', () => {
    const mockSession = {
        id: 1, name: 'Yoga Session', description: 'A relaxing yoga session',
        date: '2024-01-15', teacher_id: 1, users: [1, 2],
        createdAt: '2024-01-01', updatedAt: '2024-01-10'
    };
    const mockTeacher = { id: 1, firstName: 'John', lastName: 'Doe' };

    beforeEach(() => {
        cy.intercept('POST', '/api/auth/login', {
            body: { id: 1, username: 'yoga@studio.com', firstName: 'Admin', lastName: 'Admin', admin: true }
        }).as('login');
        cy.intercept('GET', '/api/session', [mockSession]).as('getSessions');
        cy.intercept('GET', '/api/session/1', mockSession).as('getSession');
        cy.intercept('GET', '/api/teacher/1', mockTeacher).as('getTeacher');
        cy.intercept('GET', '/api/teacher', [mockTeacher]).as('getTeachers');

        cy.visit('/login');
        cy.get('input[formControlName=email]').type('yoga@studio.com');
        cy.get('input[formControlName=password]').type('test!1234{enter}{enter}');
        cy.wait('@login');
    });

    // affichage de la liste des sessions
    it('should display sessions list', () => {
        cy.contains('Yoga Session').should('be.visible');
    });

    // création session
    it('should create session', () => {
        cy.intercept('POST', '/api/session', { statusCode: 201, body: mockSession }).as('createSession');
        cy.contains('button', 'Create').click();
        cy.get('input[formControlName=name]').type('New Session');
        cy.get('input[formControlName=date]').type('2024-02-01');
        cy.get('mat-select[formControlName=teacher_id]').click();
        cy.get('mat-option').first().click();
        cy.get('textarea[formControlName=description]').type('Description');
        cy.get('button[type=submit]').click();
        cy.wait('@createSession');
        cy.url().should('include', '/sessions');
    });

    // suppression session
    it('should delete session', () => {
        cy.intercept('DELETE', '/api/session/1', { statusCode: 200 }).as('deleteSession');
        cy.contains('button', 'Detail').click();
        cy.wait('@getSession');
        cy.contains('button', 'Delete').click();
        cy.wait('@deleteSession');
        cy.url().should('include', '/sessions');
    });

    // modification session
    it('should update session', () => {
        cy.intercept('PUT', '/api/session/1', { statusCode: 200, body: mockSession }).as('updateSession');
        cy.contains('button', 'Edit').click();
        cy.wait('@getSession');
        cy.get('input[formControlName=name]').clear().type('Updated Session');
        cy.get('button[type=submit]').click();
        cy.wait('@updateSession');
        cy.url().should('include', '/sessions');
    });
});

describe('Sessions spec (User)', () => {
    const mockSession = {
        id: 1, name: 'Yoga Session', description: 'A relaxing yoga session',
        date: '2024-01-15', teacher_id: 1, users: [],
        createdAt: '2024-01-01', updatedAt: '2024-01-10'
    };
    const mockTeacher = { id: 1, firstName: 'John', lastName: 'Doe' };

    beforeEach(() => {
        cy.intercept('POST', '/api/auth/login', {
            body: { id: 1, username: 'user@studio.com', firstName: 'User', lastName: 'User', admin: false }
        }).as('login');
        cy.intercept('GET', '/api/session', [mockSession]).as('getSessions');
        cy.intercept('GET', '/api/session/1', mockSession).as('getSession');
        cy.intercept('GET', '/api/teacher/1', mockTeacher).as('getTeacher');

        cy.visit('/login');
        cy.get('input[formControlName=email]').type('user@studio.com');
        cy.get('input[formControlName=password]').type('test!1234{enter}{enter}');
        cy.wait('@login');
    });

    it('should display Participate button and participate', () => {
        cy.intercept('POST', '/api/session/1/participate/1', { statusCode: 200 }).as('participate');

        cy.contains('button', 'Detail').click();
        cy.wait('@getSession');

        cy.contains('button', 'Participate').should('be.visible').click();
        cy.wait('@participate');
    });

    it('should display Do not participate button and unparticipate', () => {
        // Mock session where user is already participating
        const participatingSession = { ...mockSession, users: [1] };
        cy.intercept('GET', '/api/session/1', participatingSession).as('getSessionParticipating');
        cy.intercept('DELETE', '/api/session/1/participate/1', { statusCode: 200 }).as('unparticipate');

        cy.contains('button', 'Detail').click();
        cy.wait('@getSessionParticipating');

        cy.contains('button', 'Do not participate').should('be.visible').click();
        cy.wait('@unparticipate');
    });
});


