package ec.edu.espe.bookstoreapp.controller;

import ec.edu.espe.bookstoreapp.exception.InvalidValueException;
import ec.edu.espe.bookstoreapp.model.Administrator;
import ec.edu.espe.bookstoreapp.model.AdministratorMongoPersistence;
import java.util.List;
import java.util.regex.Pattern;

public final class UserController {
    private static final Pattern USER_NAME = Pattern.compile("^[A-Za-z0-9._-]{3,30}$");
    private static final int MIN_PASSWORD = 6;
    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASSWORD = "admin123";

    private UserController() {
    }

    public static boolean ensureDefaultAdministrator() {
        if (!AdministratorMongoPersistence.isEmpty()) {
            return false;
        }
        return AdministratorMongoPersistence.saveAdministrator(
                new Administrator(DEFAULT_USER, PasswordHasher.hash(DEFAULT_PASSWORD)));
    }

    public static List<Administrator> list() {
        return AdministratorMongoPersistence.loadAll();
    }

    public static void create(String userName, String password, String confirmPassword)
            throws InvalidValueException {
        String user = validateUserName(userName);
        validatePassword(password, confirmPassword);
        boolean saved = AdministratorMongoPersistence.saveAdministrator(
                new Administrator(user, PasswordHasher.hash(password)));
        if (!saved) {
            throw new InvalidValueException("Ya existe un usuario llamado \"" + user + "\".");
        }
    }

    public static void changePassword(String userName, String password, String confirmPassword)
            throws InvalidValueException {
        validatePassword(password, confirmPassword);
        if (userName == null || AdministratorMongoPersistence.findByUserName(userName) == null) {
            throw new InvalidValueException("El usuario ya no existe. Actualice la lista.");
        }
        AdministratorMongoPersistence.changePassword(userName, PasswordHasher.hash(password));
    }

    public static void delete(String userName, String currentUser) throws InvalidValueException {
        if (userName == null || AdministratorMongoPersistence.findByUserName(userName) == null) {
            throw new InvalidValueException("El usuario ya no existe. Actualice la lista.");
        }
        if (userName.equals(currentUser)) {
            throw new InvalidValueException("No puede eliminar el usuario con el que inició sesión.");
        }
        if (AdministratorMongoPersistence.loadAll().size() <= 1) {
            throw new InvalidValueException("Debe existir al menos un usuario en el sistema.");
        }
        AdministratorMongoPersistence.delete(userName);
    }

    private static String validateUserName(String userName) throws InvalidValueException {
        String user = userName == null ? "" : userName.trim();
        if (user.isEmpty()) {
            throw new InvalidValueException("Ingrese el nombre de usuario.");
        }
        if (!USER_NAME.matcher(user).matches()) {
            throw new InvalidValueException("Usuario: 3 a 30 caracteres, sin espacios (letras, números, . _ -).");
        }
        return user;
    }

    private static void validatePassword(String password, String confirmPassword) throws InvalidValueException {
        if (password == null || password.isEmpty()) {
            throw new InvalidValueException("Ingrese la contraseña.");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new InvalidValueException("La contraseña debe tener al menos " + MIN_PASSWORD + " caracteres.");
        }
        if (!password.equals(confirmPassword)) {
            throw new InvalidValueException("Las contraseñas no coinciden.");
        }
    }
}
