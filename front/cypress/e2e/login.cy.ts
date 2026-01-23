describe('Login spec', () => {
  beforeEach(() => {
    cy.visit('/login');
  });

  // connexion réussie
  it('should login successfully', () => {
    cy.intercept('POST', '/api/auth/login', {
      body: { id: 1, username: 'userName', firstName: 'firstName', lastName: 'lastName', admin: true }
    }).as('login');
    cy.intercept('GET', '/api/session', []).as('session');

    cy.get('input[formControlName=email]').type('yoga@studio.com');
    cy.get('input[formControlName=password]').type('test!1234{enter}{enter}');

    cy.wait('@login');
    cy.url().should('include', '/sessions');
  });

  // erreur en cas de mauvais login/password
  it('should show error on login failure', () => {
    cy.intercept('POST', '/api/auth/login', { statusCode: 401, body: { message: 'Invalid credentials' } }).as('loginFailed');

    cy.get('input[formControlName=email]').type('wrong@email.com');
    cy.get('input[formControlName=password]').type('wrongpassword{enter}{enter}');

    cy.wait('@loginFailed');
    cy.get('.error').should('be.visible');
  });

  // erreur si champ obligatoire absent
  it('should have submit disabled when field is missing', () => {
    cy.get('input[formControlName=email]').type('yoga@studio.com');
    cy.get('button[type=submit]').should('be.disabled');
  });
});
