package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Administrator;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public class AuthController {
    private Administrator currentAdmin;

    public AuthController() {
        this.currentAdmin = null;
    }

    public AuthController(Administrator currentAdmin) {
        this.currentAdmin = currentAdmin;
    }

    public boolean login(String username, String password) {
        return this.currentAdmin != null && this.currentAdmin.validateCredentials(username, password);
    }

    public void logout() {
        this.currentAdmin = null;
    }

    public Administrator getCurrentAdmin() {
        return currentAdmin;
    }

    public void setCurrentAdmin(Administrator currentAdmin) {
        this.currentAdmin = currentAdmin;
    }
}