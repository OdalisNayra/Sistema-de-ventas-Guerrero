package capaEntidad;

import java.math.BigDecimal;

public class Impuesto {
  private Integer Id;
  private String  Nombre;
  private BigDecimal Tasa;
  private String  CodigoSunat;

  public Integer getId() { return Id; }
  public void setId(Integer id) { Id = id; }

  public String getNombre() { return Nombre; }
  public void setNombre(String nombre) { Nombre = nombre; }

  public BigDecimal getTasa() { return Tasa; }
  public void setTasa(BigDecimal tasa) { Tasa = tasa; }

  public String getCodigoSunat() { return CodigoSunat; }
  public void setCodigoSunat(String codigoSunat) { CodigoSunat = codigoSunat; }
}
