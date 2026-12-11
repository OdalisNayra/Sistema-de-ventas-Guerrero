package capaEntidad;

import java.math.BigDecimal;

public class UnidadMedida {
  private Integer Id;
  private String  Codigo;
  private String  Nombre;
  private BigDecimal FactorBase;

  public Integer getId() { return Id; }
  public void setId(Integer id) { Id = id; }

  public String getCodigo() { return Codigo; }
  public void setCodigo(String codigo) { Codigo = codigo; }

  public String getNombre() { return Nombre; }
  public void setNombre(String nombre) { Nombre = nombre; }

  public BigDecimal getFactorBase() { return FactorBase; }
  public void setFactorBase(BigDecimal factorBase) { FactorBase = factorBase; }
}
