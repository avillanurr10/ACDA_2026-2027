package model;

public class Cliente {
    private int id;
    private String nombre;
    private String dni;
    private String telefono;
    private String correo;

    public Cliente(int id, String nombre, String dni, String telefono, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.correo = correo;
    }

    public Cliente(String nombre, String dni, String telefono, String correo) {
        this(0, nombre, dni, telefono, correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return "#%d | %s | DNI: %s | Teléfono: %s | %s".formatted(id, nombre, dni, telefono == null ? "—" : telefono, correo);
    }
}
