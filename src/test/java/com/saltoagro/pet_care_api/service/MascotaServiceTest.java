package com.saltoagro.pet_care_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.saltoagro.pet_care_api.dto.AplicarVacunaRequest;
import com.saltoagro.pet_care_api.dto.MascotaResponse;
import com.saltoagro.pet_care_api.exception.MascotaNoEncontradaException;
import com.saltoagro.pet_care_api.exception.VacunaVigenteException;
import com.saltoagro.pet_care_api.model.Especie;
import com.saltoagro.pet_care_api.model.Mascota;
import com.saltoagro.pet_care_api.model.Usuario;
import com.saltoagro.pet_care_api.model.Vacuna;
import com.saltoagro.pet_care_api.model.Vacunacion;
import com.saltoagro.pet_care_api.repository.MascotaRepository;
import com.saltoagro.pet_care_api.repository.UsuarioRepository;
import com.saltoagro.pet_care_api.repository.VacunacionRepository;

@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    @Mock
    MascotaRepository mascotaRepository;
    @Mock
    UsuarioRepository usuarioRepository;
    @Mock
    VacunaService vacunaService;
    @Mock
    VacunacionRepository vacunacionRepository;

    @InjectMocks
    MascotaService mascotaService;

    private Mascota mascotaDeAna;

    @BeforeEach
    void setUp() {
        Usuario ana = new Usuario();
        ana.setUsername("ana");

        mascotaDeAna = new Mascota();
        mascotaDeAna.setId(10L);
        mascotaDeAna.setNombre("Firulais");
        mascotaDeAna.setEspecie(Especie.PERRO);
        mascotaDeAna.setUsuario(ana);
    }

    @Test
    void duenoPuedeVerSuMascota() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaDeAna));

        MascotaResponse respuesta = mascotaService.obtenerPorId(10L, "ana", false);

        assertEquals("Firulais", respuesta.getNombre());
    }

    @Test
    void otroUsuarioNoPuedeVerLaMascota() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaDeAna));

        assertThrows(AccessDeniedException.class,
                () -> mascotaService.obtenerPorId(10L, "bruno", false));
    }

    @Test
    void usuarioPrivilegiadoPuedeVerMascotaAjena() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaDeAna));

        assertDoesNotThrow(() -> mascotaService.obtenerPorId(10L, "vet", true));
    }

    @Test
    void mascotaInexistenteLanzaNoEncontrada() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MascotaNoEncontradaException.class,
                () -> mascotaService.obtenerPorId(99L, "ana", false));
    }

    @Test
    void noAplicaLaVacunaSiYaHayUnaVigente() {
        Vacuna vacuna = vacunaConId(1L);
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaDeAna));
        when(vacunaService.obtenerPorId(1L)).thenReturn(vacuna);
        when(vacunacionRepository.existsByMascotaIdAndVacunaIdAndFechaVencimientoAfter(
                eq(10L), eq(1L), any(LocalDate.class))).thenReturn(true);

        assertThrows(VacunaVigenteException.class,
                () -> mascotaService.aplicarVacuna(10L, request(1L, LocalDate.now()), "ana", false));

        verify(vacunacionRepository, never()).save(any());
    }

    @Test
    void aplicaLaVacunaYCalculaElVencimiento() {
        Vacuna vacuna = vacunaConId(1L);
        LocalDate fecha = LocalDate.of(2026, 3, 15);
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascotaDeAna));
        when(vacunaService.obtenerPorId(1L)).thenReturn(vacuna);

        mascotaService.aplicarVacuna(10L, request(1L, fecha), "ana", false);

        ArgumentCaptor<Vacunacion> captor = ArgumentCaptor.forClass(Vacunacion.class);
        verify(vacunacionRepository).save(captor.capture());
        assertEquals(fecha.plusMonths(12), captor.getValue().getFechaVencimiento());
    }

    private Vacuna vacunaConId(Long id) {
        Vacuna vacuna = new Vacuna("Antirrábica", "Previene la rabia", 12);
        vacuna.setId(id);
        return vacuna;
    }

    private AplicarVacunaRequest request(Long vacunaId, LocalDate fecha) {
        AplicarVacunaRequest request = new AplicarVacunaRequest();
        request.setVacunaId(vacunaId);
        request.setFechaAplicacion(fecha);
        request.setVeterinario("Dr. Test");
        return request;
    }
}