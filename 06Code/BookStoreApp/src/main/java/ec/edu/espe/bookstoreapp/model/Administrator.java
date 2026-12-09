package ec.edu.espe.bookstoreapp.model;

/**
 *
 * @author Nestor Olivo 404 Founders, @ESPE
 */
public class Administrator {
    private static int idCurrent = 1;
    private int idAdmin;
    private String username;
    private String password;

    public Administrator() {
        this.idAdmin = idCurrent++;
    }

    public Administrator(String username, String password) {
        this.idAdmin = idCurrent++;
        this.username = username;
        this.password = password;
    }

    public boolean validateCredentials(String username, String password) {
        if (this.username == null || this.password == null || username == null || password == null) {
            return false;
        }
        return this.username.equals(username) && this.password.equals(password);
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Administrator.idCurrent = idCurrent;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Administrator{"
                + "idAdmin=" + idAdmin
                + ", username='" + username + '\''
                + '}';
    }
}