describe('Register spec', () => {
    beforeEach(() => {
        cy.visit('/register');
    });

    // création de compte réussie
    it('should register successfully', () => {
        cy.intercept('POST', '/api/auth/register', { statusCode: 200, body: {} }).as('register');

        cy.get('input[formControlName=firstName]').type('John');
        cy.get('input[formControlName=lastName]').type('Doe');
        cy.get('input[formControlName=email]').type('test@test.com');
        cy.get('input[formControlName=password]').type('password123');
        cy.get('button[type=submit]').click();

        cy.wait('@register');
        cy.url().should('include', '/login');
    });

    // erreur si champ obligatoire absent
    it('should have submit disabled when field is missing', () => {
        cy.get('input[formControlName=firstName]').type('John');
        cy.get('input[formControlName=lastName]').type('Doe');
        cy.get('input[formControlName=email]').type('test@test.com');
        // password is empty
        cy.get('button[type=submit]').should('be.disabled');
    });
});
