package com.saltoagro.pet_care_api.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.saltoagro.pet_care_api.model.Mascota;
import com.saltoagro.pet_care_api.model.Vacuna;

class VacunacionApiTest extends ApiTestBase {

    private Vacuna vacuna;
    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        vacuna = vacunaRepository.save(new Vacuna("VacunaDeTest", "Solo para tests", 12));
        mascota = crearMascota("ana", "Firulais");
    }

    @Test
    void bodyVacioDevuelve400() throws Exception {
        mockMvc.perform(post("/vacunaciones/mascotas/{id}", mascota.getId())
                .header("Authorization", bearer("ana"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void fechaFuturaDevuelve400() throws Exception {
        aplicar(LocalDate.now().plusDays(1)).andExpect(status().isBadRequest());
    }

    @Test
    void aplicacionValidaDevuelve204() throws Exception {
        aplicar(LocalDate.now()).andExpect(status().isNoContent());
    }

    @Test
    void noSePuedeAplicarDosVecesUnaVacunaVigente() throws Exception {
        aplicar(LocalDate.now()).andExpect(status().isNoContent());
        aplicar(LocalDate.now()).andExpect(status().isConflict());
    }

    @Test
    void vacunaVencidaSinRenovarApareceEnVencidas() throws Exception {
        aplicar(LocalDate.now().minusMonths(18)).andExpect(status().isNoContent());

        vencidas().andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void vacunaRenovadaNoApareceEnVencidas() throws Exception {
        aplicar(LocalDate.now().minusMonths(18)).andExpect(status().isNoContent());
        aplicar(LocalDate.now().minusMonths(1)).andExpect(status().isNoContent());

        vencidas().andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void vacunaVigenteNoApareceEnVencidas() throws Exception {
        aplicar(LocalDate.now()).andExpect(status().isNoContent());

        vencidas().andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private ResultActions aplicar(LocalDate fecha) throws Exception {
        String body = """
                {"vacunaId": %d, "fechaAplicacion": "%s", "veterinario": "Dr. Test"}
                """.formatted(vacuna.getId(), fecha);

        return mockMvc.perform(post("/vacunaciones/mascotas/{id}", mascota.getId())
                .header("Authorization", bearer("ana"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions vencidas() throws Exception {
        return mockMvc.perform(get("/vacunaciones/mascotas/{id}/vencidas", mascota.getId())
                .header("Authorization", bearer("ana")));
    }
}