package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Administrator;
import ec.edu.espe.bookstoreapp.model.AdministratorMongoPersistence;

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
    
    public boolean authenticate(String userName, String password) {
        Administrator administrator = AdministratorMongoPersistence.findAdministrator(
                userName, Operations.encryptPassword(password));
        if (administrator == null) {
            return false;
        }
        this.currentAdmin = administrator;
        return true;
    }
    
    public boolean register(String userName, String password, String confirmPassword) throws InvalidValueException {
        if (userName.isEmpty() || password.isEmpty()) {
            throw new InvalidValueException("Ingrese usuario y contraseña");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidValueException("Las contraseñas no coinciden");
        }
        return AdministratorMongoPersistence.saveAdministrator(
                new Administrator(userName, Operations.encryptPassword(password)));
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