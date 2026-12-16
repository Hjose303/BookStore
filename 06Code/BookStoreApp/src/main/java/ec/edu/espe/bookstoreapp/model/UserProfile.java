package ec.edu.espe.bookstoreapp.model;

/**
 * Perfiles de usuario del sistema. Cada perfil ve un menú distinto (ver FrmMenu).
 * <ul>
 *   <li>ADMINISTRADOR: acceso completo, incluye editar y eliminar registros.</li>
 *   <li>VENDEDOR: consulta de productos, ventas, clientes y reportes de ventas.</li>
 *   <li>CONTADOR: consulta de productos y todos los reportes económicos.</li>
 * </ul>
 */
public enum UserProfile {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CONTADOR("Contador");

    private final String label;

    UserProfile(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canSell() {
        return this == ADMINISTRADOR || this == VENDEDOR;
    }

    public boolean canManageInventory() {
        return this == ADMINISTRADOR;
    }

    public boolean canSeeReports() {
        return this == ADMINISTRADOR || this == CONTADOR;
    }

    public boolean canEditRecords() {
        return this == ADMINISTRADOR;
    }

    /** Las cuentas creadas antes de existir los perfiles no guardan este dato y se tratan como administrador. */
    public static UserProfile fromText(String text) {
        if (text != null) {
            for (UserProfile profile : values()) {
                if (profile.name().equalsIgnoreCase(text.trim())) {
                    return profile;
                }
            }
        }
        return ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return label;
    }
}
