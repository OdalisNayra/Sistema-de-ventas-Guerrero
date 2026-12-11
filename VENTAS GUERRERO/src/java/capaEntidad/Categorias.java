package capaEntidad;

public class Categorias {
  private Integer IDCategoria;
  private String  NombreCategoria;
  private String  Descripcion;

  public Integer getIDCategoria() { return IDCategoria; }
  public void setIDCategoria(Integer IDCategoria) { this.IDCategoria = IDCategoria; }

  public String getNombreCategoria() { return NombreCategoria; }
  public void setNombreCategoria(String nombreCategoria) { NombreCategoria = nombreCategoria; }

  public String getDescripcion() { return Descripcion; }
  public void setDescripcion(String descripcion) { Descripcion = descripcion; }
}
