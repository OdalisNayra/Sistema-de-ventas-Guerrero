package capaEntidad;

public class Rol {
    private Integer Id;
    private String Nombre;

    public Rol() {}
    public Rol(Integer id, String nombre){ this.Id=id; this.Nombre=nombre; }

    public Integer getId() { return Id; }
    public void setId(Integer id) { Id = id; }

    public String getNombre() { return Nombre; }
    public void setNombre(String nombre) { Nombre = nombre; }
}
