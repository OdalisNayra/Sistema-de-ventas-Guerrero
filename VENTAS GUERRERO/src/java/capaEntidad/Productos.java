package capaEntidad;

public class Productos {
  private Integer IDProducto;
  private String  SKU;
  private String  Barcode;
  private String  Nombre;
  private String  Descripcion;
  private Double  PrecioUnitario;
  private Double  StockMinimo;
  private Integer IDCategoria;
  private Integer UnidadBaseId;
  private Integer ImpuestoId;
  private Boolean Activo;
  private Double  StockActual;
  
  public Integer getIDProducto() { return IDProducto; }
  public void setIDProducto(Integer IDProducto) { this.IDProducto = IDProducto; }

  public String getSKU() { return SKU; }
  public void setSKU(String SKU) { this.SKU = SKU; }

  public String getBarcode() { return Barcode; }
  public void setBarcode(String barcode) { Barcode = barcode; }

  public String getNombre() { return Nombre; }
  public void setNombre(String nombre) { Nombre = nombre; }

  public String getDescripcion() { return Descripcion; }
  public void setDescripcion(String descripcion) { Descripcion = descripcion; }

  public Double getPrecioUnitario() { return PrecioUnitario; }
  public void setPrecioUnitario(Double precioUnitario) { PrecioUnitario = precioUnitario; }

  public Double getStockMinimo() { return StockMinimo; }
  public void setStockMinimo(Double stockMinimo) { StockMinimo = stockMinimo; }

  public Integer getIDCategoria() { return IDCategoria; }
  public void setIDCategoria(Integer IDCategoria) { this.IDCategoria = IDCategoria; }

  public Integer getUnidadBaseId() { return UnidadBaseId; }
  public void setUnidadBaseId(Integer unidadBaseId) { UnidadBaseId = unidadBaseId; }

  public Integer getImpuestoId() { return ImpuestoId; }
  public void setImpuestoId(Integer impuestoId) { ImpuestoId = impuestoId; }

  public Boolean getActivo() { return Activo; }
  public void setActivo(Boolean activo) { Activo = activo; }
  
  public Double getStockActual() { return StockActual; }
  public void setStockActual(Double stockActual) { StockActual = stockActual; }
}
