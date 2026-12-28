package com.saltoagro.pet_care_api.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.saltoagro.pet_care_api.model.Mascota;

class SeguridadApiTest extends ApiTestBase {

    private static final String LOGIN_OK = """
            {"username": "ana", "password": "password123"}
            """;

    @Test
    void loginConPasswordIncorrectaDevuelve401() throws Exception {
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "ana", "password": "incorrecta1"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginCorrectoDevuelveToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LOGIN_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginIgnoraUnTokenInvalidoEnElHeader() throws Exception {
        mockMvc.perform(post("/auth/login")
                .header("Authorization", "Bearer abc")
                .contentType(MediaType.APPLICATION_JSON)
                .content(LOGIN_OK))
                .andExpect(status().isOk());
    }

    @Test
    void endpointProtegidoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/mascotas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointProtegidoConTokenInvalidoDevuelve401() throws Exception {
        mockMvc.perform(get("/mascotas").header("Authorization", "Bearer abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userNoPuedeEntrarAlPanelDeAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/panel").header("Authorization", bearer("ana")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeEntrarAlPanelDeAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/panel").header("Authorization", bearer("admin")))
                .andExpect(status().isOk());
    }

    @Test
    void duenoPuedeVerSuMascota() throws Exception {
        Mascota mascota = crearMascota("ana", "Firulais");

        mockMvc.perform(get("/mascotas/{id}", mascota.getId()).header("Authorization", bearer("ana")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Firulais"));
    }

    @Test
    void noSePuedeVerLaMascotaDeOtroUsuario() throws Exception {
        Mascota mascota = crearMascota("ana", "Firulais");

        mockMvc.perform(get("/mascotas/{id}", mascota.getId()).header("Authorization", bearer("bruno")))
                .andExpect(status().isForbidden());
    }

    @Test
    void veterinarioPuedeVerMascotaAjena() throws Exception {
        Mascota mascota = crearMascota("ana", "Firulais");

        mockMvc.perform(get("/mascotas/{id}", mascota.getId()).header("Authorization", bearer("vet")))
                .andExpect(status().isOk());
    }

    @Test
    void mascotaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/mascotas/999999").header("Authorization", bearer("ana")))
                .andExpect(status().isNotFound());
    }
}