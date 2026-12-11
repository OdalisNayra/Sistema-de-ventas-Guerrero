package capaEntidad;

public class Clientes {
  private Integer IDCliente;
  private Integer TipoDocId;
  private String  NroDoc;
  private String  Nombre;
  private String  Apellido;
  private String  Direccion;
  private String  Telefono;
  private String  Email;
  private Boolean Estado;

  public Integer getIDCliente() { return IDCliente; }
  public void setIDCliente(Integer IDCliente) { this.IDCliente = IDCliente; }

  public Integer getTipoDocId() { return TipoDocId; }
  public void setTipoDocId(Integer tipoDocId) { TipoDocId = tipoDocId; }

  public String getNroDoc() { return NroDoc; }
  public void setNroDoc(String nroDoc) { NroDoc = nroDoc; }

  public String getNombre() { return Nombre; }
  public void setNombre(String nombre) { Nombre = nombre; }

  public String getApellido() { return Apellido; }
  public void setApellido(String apellido) { Apellido = apellido; }

  public String getDireccion() { return Direccion; }
  public void setDireccion(String direccion) { Direccion = direccion; }

  public String getTelefono() { return Telefono; }
  public void setTelefono(String telefono) { Telefono = telefono; }

  public String getEmail() { return Email; }
  public void setEmail(String email) { Email = email; }

  public Boolean getEstado() { return Estado; }
  public void setEstado(Boolean estado) { Estado = estado; }
}
