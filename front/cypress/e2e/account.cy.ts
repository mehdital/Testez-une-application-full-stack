describe('Account spec', () => {
    beforeEach(() => {
        cy.intercept('POST', '/api/auth/login', {
            body: { id: 1, username: 'yoga@studio.com', firstName: 'Admin', lastName: 'Admin', admin: true }
        }).as('login');
        cy.intercept('GET', '/api/session', []).as('getSessions');
        cy.intercept('GET', '/api/user/1', {
            id: 1, email: 'yoga@studio.com', firstName: 'Admin', lastName: 'Admin', admin: true,
            createdAt: '2024-01-01', updatedAt: '2024-01-01'
        }).as('getUser');

        cy.visit('/login');
        cy.get('input[formControlName=email]').type('yoga@studio.com');
        cy.get('input[formControlName=password]').type('test!1234{enter}{enter}');
        cy.wait('@login');
    });

    // affichage des informations utilisateur
    it('should display user information', () => {
        cy.contains('Account').click();
        cy.wait('@getUser');
        cy.contains('Admin').should('be.visible');
        cy.contains('yoga@studio.com').should('be.visible');
    });
});

describe('Logout spec', () => {
    beforeEach(() => {
        cy.intercept('POST', '/api/auth/login', {
            body: { id: 1, username: 'yoga@studio.com', firstName: 'Admin', lastName: 'Admin', admin: true }
        }).as('login');
        cy.intercept('GET', '/api/session', []).as('getSessions');

        cy.visit('/login');
        cy.get('input[formControlName=email]').type('yoga@studio.com');
        cy.get('input[formControlName=password]').type('test!1234{enter}{enter}');
        cy.wait('@login');
    });

    // déconnexion de l'utilisateur
    it('should logout user', () => {
        cy.contains('Logout').click();
        cy.url().should('eq', 'http://localhost:4200/');
        cy.contains('Logout').should('not.exist');
    });
});
