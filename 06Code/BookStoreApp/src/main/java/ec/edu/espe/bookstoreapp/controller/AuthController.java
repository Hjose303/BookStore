package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.model.Administrator;
import ec.edu.espe.bookstoreapp.model.AdministratorMongoPersistence;
import ec.edu.espe.bookstoreapp.model.StorageErrors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthController {
    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());
    private static final int MAX_ATTEMPTS = 3;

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

    public boolean authenticateWithRetry(String userName, String password) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                UserController.ensureDefaultAdministrator();
                return authenticate(userName, password);
            } catch (RuntimeException ex) {
                if (!StorageErrors.isConnectionFailure(ex)) {
                    throw ex;
                }
                last = ex;
                LOGGER.log(Level.WARNING, "Intento " + attempt + " de " + MAX_ATTEMPTS
                        + " de conexion fallido al iniciar sesion.", ex);
                if (attempt < MAX_ATTEMPTS) {
                    try {
                        Thread.sleep(800L * attempt);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw ex;
                    }
                }
            }
        }
        throw last;
    }

    public boolean authenticate(String userName, String password) {
        if (userName == null || password == null || userName.isBlank() || password.isEmpty()) {
            return false;
        }
        Administrator administrator = AdministratorMongoPersistence.findByUserName(userName.trim());
        if (administrator == null) {
            return false;
        }
        String stored = administrator.getPassword();
        boolean valid;
        if (PasswordHasher.isHashed(stored)) {
            valid = PasswordHasher.verify(password, stored);
        } else {
            valid = stored != null && stored.equals(Operations.encryptPassword(password));
            if (valid) {
                String upgraded = PasswordHasher.hash(password);
                try {
                    AdministratorMongoPersistence.updatePassword(administrator, stored, upgraded);
                    administrator.setPassword(upgraded);
                } catch (RuntimeException ex) {
                    LOGGER.log(Level.WARNING, "No se pudo actualizar la contrasena al formato seguro.", ex);
                }
            }
        }
        if (!valid) {
            return false;
        }
        this.currentAdmin = administrator;
        return true;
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
