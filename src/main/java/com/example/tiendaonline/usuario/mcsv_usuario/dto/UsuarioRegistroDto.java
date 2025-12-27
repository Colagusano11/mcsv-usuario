package com.example.tiendaonline.usuario.mcsv_usuario.dto;

public class UsuarioRegistroDto {

  private String name;
  private String email;

  private Long id;


  private String pais;
  private String provincia;
  private String codigoPostal;
  private String direccionPrimaria;
  private String direccionSecundaria;



  public UsuarioRegistroDto(){}

  

  public String getName() {
    return name;
  }
  public void setName(String name) {
    this.name = name;
  }
  public String getEmail() {
    return email;
  }
  public void setEmail(String email) {
    this.email = email;
  }
  public String getPais() {
    return pais;
  }
  public void setPais(String pais) {
    this.pais = pais;
  }
  public String getProvincia() {
    return provincia;
  }
  public void setProvincia(String provincia) {
    this.provincia = provincia;
  }
  public String getCodigoPostal() {
    return codigoPostal;
  }
  public void setCodigoPostal(String codigoPostal) {
    this.codigoPostal = codigoPostal;
  }
  public String getDireccionPrimaria() {
    return direccionPrimaria;
  }
  public void setDireccionPrimaria(String direccionPrimaria) {
    this.direccionPrimaria = direccionPrimaria;
  }
  public String getDireccionSecundaria() {
    return direccionSecundaria;
  }
  public void setDireccionSecundaria(String direccionSecundaria) {
    this.direccionSecundaria = direccionSecundaria;
  }



  public Long getId() {
    return id;
  }



  public void setId(Long id) {
    this.id = id;
  }



  


}
