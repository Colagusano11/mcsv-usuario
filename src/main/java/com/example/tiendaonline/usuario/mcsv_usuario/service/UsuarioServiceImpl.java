package com.example.tiendaonline.usuario.mcsv_usuario.service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Random;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.tiendaonline.usuario.mcsv_usuario.config.EmailService;
import com.example.tiendaonline.usuario.mcsv_usuario.config.JwtService;
import com.example.tiendaonline.usuario.mcsv_usuario.dto.AuthUsuario;
import com.example.tiendaonline.usuario.mcsv_usuario.dto.UsuarioDto;
import com.example.tiendaonline.usuario.mcsv_usuario.dto.UsuarioLogin;
import com.example.tiendaonline.usuario.mcsv_usuario.dto.UsuarioRegistro;
import com.example.tiendaonline.usuario.mcsv_usuario.dto.UsuarioRegistroDto;
import com.example.tiendaonline.usuario.mcsv_usuario.models.Usuario;
import com.example.tiendaonline.usuario.mcsv_usuario.repository.UsuarioRepository;

@Service
public class UsuarioServiceImpl implements UsuarioService{

    private final EmailService emailService;

  private final UsuarioRepository repository;
  private final PasswordEncoder pass;
  private final JwtService service;
  private final PasswordEncoder encoder;

  

  public UsuarioServiceImpl(UsuarioRepository repository, PasswordEncoder pass, JwtService service, PasswordEncoder encoder, EmailService emailService) {
    this.repository = repository;
    this.pass = pass;
    this.service = service;
    this.encoder=encoder;
    this.emailService = emailService;
  }


@Override
public List<UsuarioRegistroDto> getAll() {
    List<Usuario> usuarios = repository.findAll();

    List<UsuarioRegistroDto> usuarioRegistro = new ArrayList<>();

    for (Usuario u : usuarios) {
        UsuarioRegistroDto ur = new UsuarioRegistroDto();
        ur.setName(u.getName());
        ur.setEmail(u.getEmail());
        ur.setPais(u.getPais());
        ur.setProvincia(u.getProvincia());
        ur.setCodigoPostal(u.getCodigoPostal());
        ur.setDireccionPrimaria(u.getDireccionPrimaria());
        ur.setDireccionSecundaria(u.getDireccionSecundaria());

        usuarioRegistro.add(ur);
    }

    return usuarioRegistro;
}


  @Override
  public UsuarioDto registrar(UsuarioRegistro user){
      if(repository.findByEmail(user.getEmail()).isPresent()){
        throw new IllegalAccessError("Usuario ya registado");
      }

      Usuario userN = new Usuario();
      userN.setEmail(user.getEmail());
      userN.setPassword(pass.encode(user.getPassword()));
      userN.setVerificado(false);

      String codigo = String.format("%06d", new Random().nextInt(1_000_000));
      userN.setCodigoVerifacion(codigo);
      userN.setCodigoExpira(LocalDateTime.now().plusMinutes(10));

     Usuario usuarioGuardado = repository.save(userN);

     emailService.enviarCodigoDeVerificacion(usuarioGuardado.getEmail(), codigo);

     UsuarioDto dto = new UsuarioDto();
     dto.setEmail(usuarioGuardado.getEmail());
     dto.setMessage("Usuario registrado con Exito. Revisa tu correo para verificar la cuenta");

     return dto;

  }

    @Override
    public AuthUsuario login(UsuarioLogin login) {
    Usuario usuario = repository.findByEmail(login.getEmail())
        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    // 1. Comprobar contraseña primero
    if (!pass.matches(login.getPassword(), usuario.getPassword())) {
        throw new RuntimeException("Contraseña invalida");
    }

    // 2. Calcular el rol
    String role = usuario.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";

    // 3. Generar token
    String token = service.generarToken(usuario.getEmail(), role);

    // 4. Devolver token + datos
    AuthUsuario auth = new AuthUsuario();
    auth.setEmail(usuario.getEmail());
    auth.setToken(token); // asegúrate de tener este campo en AuthUsuario

    return auth;
}

    @Override
    public AuthUsuario loginGoogle(String email) {
    // Buscar o crear usuario solo con email
    Usuario usuario = repository.findByEmail(email)
        .orElseGet(() -> {
            Usuario u = new Usuario();
            u.setEmail(email);
            u.setAdmin(false);
            String randomPass = UUID.randomUUID().toString();
            u.setPassword(encoder.encode(randomPass));



            return repository.save(u);
        });

    String role = usuario.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
    String token = service.generarToken(email, role);

    AuthUsuario auth = new AuthUsuario();
    auth.setEmail(email);
    auth.setToken(token);
    return auth;
}



      @Override
    public UsuarioRegistroDto actualizarPerfil(String email, UsuarioRegistroDto datos) {
    Usuario usuario = repository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    usuario.setName(datos.getName());
    usuario.setCodigoPostal(datos.getCodigoPostal());
    usuario.setDireccionPrimaria(datos.getDireccionPrimaria());
    usuario.setDireccionSecundaria(datos.getDireccionSecundaria());
    usuario.setPais(datos.getPais());
    usuario.setProvincia(datos.getProvincia());

    Usuario actualizado = repository.save(usuario);

    UsuarioRegistroDto dto = new UsuarioRegistroDto();
    dto.setEmail(actualizado.getEmail());
    dto.setName(actualizado.getName());
    dto.setCodigoPostal(actualizado.getCodigoPostal());
    dto.setDireccionPrimaria(actualizado.getDireccionPrimaria());
    dto.setDireccionSecundaria(actualizado.getDireccionSecundaria());
    dto.setPais(actualizado.getPais());
    dto.setProvincia(actualizado.getProvincia());
    return dto;
}

   
   @Override
  public UsuarioRegistroDto verUser(String email){
    Usuario usuario = repository.findByEmail(email).orElseThrow(()-> new RuntimeException("Usuario no encontrado"));

    UsuarioRegistroDto dto = new UsuarioRegistroDto();
    dto.setEmail(usuario.getEmail());
    dto.setName(usuario.getName());
    dto.setCodigoPostal(usuario.getCodigoPostal());
    dto.setDireccionPrimaria(usuario.getDireccionPrimaria());
    dto.setDireccionSecundaria(usuario.getDireccionSecundaria());
    dto.setPais(usuario.getPais());
    dto.setProvincia(usuario.getProvincia());

    return dto;
  }

  @Override
  public void deleteUsuario(String email){
   Usuario userD = repository.findByEmail(email)
   .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));

   repository.delete(userD);

   }

   @Override
public void verificarCodigo(String email, String codigo) {
    Usuario usuario = repository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    if (usuario.isVerificado()) {
        throw new RuntimeException("Usuario ya verificado");
    }

    if (usuario.getCodigoVerifacion() == null ||
        !usuario.getCodigoVerifacion().equals(codigo)) {
        throw new RuntimeException("Código incorrecto");
    }

    if (usuario.getCodigoExpira().isBefore(LocalDateTime.now())) {
        throw new RuntimeException("Código expirado");
    }

    usuario.setVerificado(true);
    usuario.setCodigoVerifacion(null);
    usuario.setCodigoExpira(null);
    repository.save(usuario);
}



  }




