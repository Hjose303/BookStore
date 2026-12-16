package ec.edu.espe.bookstoreapp.controller;

import com.mongodb.MongoSocketException;
import com.mongodb.MongoTimeoutException;
import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Administrator;
import ec.edu.espe.bookstoreapp.model.AdministratorMongoPersistence;
<<<<<<< HEAD
import ec.edu.espe.bookstoreapp.model.UserProfile;
=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class AuthController {
    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());
    private static final Pattern USER_NAME = Pattern.compile("^[A-Za-z0-9._-]{3,30}$");
    private static final int MIN_PASSWORD = 6;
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
                return authenticate(userName, password);
            } catch (MongoTimeoutException | MongoSocketException ex) {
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
            // Cuenta creada con la version anterior: se valida y se migra al hash seguro en el primer ingreso.
            valid = stored != null && stored.equals(Operations.encryptPassword(password));
            if (valid) {
                String upgraded = PasswordHasher.hash(password);
                try {
                    AdministratorMongoPersistence.updatePassword(administrator, stored, upgraded);
                    administrator.setPassword(upgraded);
                } catch (RuntimeException ex) {
                    // El ingreso es valido igual; se intentara migrar en el proximo inicio de sesion.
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

    public boolean register(String userName, String password, String confirmPassword) throws InvalidValueException {
<<<<<<< HEAD
        return register(userName, password, confirmPassword, UserProfile.ADMINISTRADOR);
    }

    public boolean register(String userName, String password, String confirmPassword, UserProfile profile)
            throws InvalidValueException {
=======
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
        String user = userName == null ? "" : userName.trim();
        if (user.isEmpty() || password == null || password.isEmpty()) {
            throw new InvalidValueException("Ingresa usuario y contraseña.");
        }
        if (!USER_NAME.matcher(user).matches()) {
            throw new InvalidValueException("Usuario: 3 a 30 caracteres, sin espacios (letras, números, . _ -).");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new InvalidValueException("La contraseña debe tener al menos " + MIN_PASSWORD + " caracteres.");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidValueException("Las contraseñas no coinciden.");
        }
<<<<<<< HEAD
        return AdministratorMongoPersistence.saveAdministrator(new Administrator(user, PasswordHasher.hash(password), profile));
=======
        return AdministratorMongoPersistence.saveAdministrator(new Administrator(user, PasswordHasher.hash(password)));
>>>>>>> 362d8fd79eb8893b610ba4584ad9c88a07be73f9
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
