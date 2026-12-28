package com.saltoagro.pet_care_api.api;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.saltoagro.pet_care_api.model.Especie;
import com.saltoagro.pet_care_api.model.Mascota;
import com.saltoagro.pet_care_api.model.Rol;
import com.saltoagro.pet_care_api.model.Usuario;
import com.saltoagro.pet_care_api.repository.MascotaRepository;
import com.saltoagro.pet_care_api.repository.RolRepository;
import com.saltoagro.pet_care_api.repository.UsuarioRepository;
import com.saltoagro.pet_care_api.repository.VacunaRepository;
import com.saltoagro.pet_care_api.security.jwt.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class ApiTestBase {

    protected static final String PASSWORD = "password123";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected RolRepository rolRepository;
    @Autowired
    protected UsuarioRepository usuarioRepository;
    @Autowired
    protected MascotaRepository mascotaRepository;
    @Autowired
    protected VacunaRepository vacunaRepository;
    @Autowired
    protected PasswordEncoder passwordEncoder;
    @Autowired
    protected JwtService jwtService;
    @Autowired
    protected UserDetailsService userDetailsService;

    @BeforeEach
    void crearUsuarios() {
        crearUsuario("ana", "USER");
        crearUsuario("bruno", "USER");
        crearUsuario("vet", "VETERINARIO");
        crearUsuario("admin", "ADMIN");
    }

    protected Usuario crearUsuario(String username, String rol) {
        Rol entidadRol = rolRepository.findByNombre(rol)
                .orElseGet(() -> rolRepository.save(new Rol(rol)));

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(PASSWORD));
        usuario.getRoles().add(entidadRol);
        return usuarioRepository.save(usuario);
    }

    protected Mascota crearMascota(String dueno, String nombre) {
        Mascota mascota = new Mascota();
        mascota.setNombre(nombre);
        mascota.setEspecie(Especie.PERRO);
        mascota.setUsuario(usuarioRepository.findByUsername(dueno).orElseThrow());
        return mascotaRepository.save(mascota);
    }

    protected String bearer(String username) {
        return "Bearer " + jwtService.generarToken(userDetailsService.loadUserByUsername(username));
    }
}