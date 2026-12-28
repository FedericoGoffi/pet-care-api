package com.saltoagro.pet_care_api.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.saltoagro.pet_care_api.model.Vacunacion;

@Repository
public interface VacunacionRepository extends JpaRepository<Vacunacion, Long> {

        boolean existsByMascotaIdAndVacunaIdAndFechaVencimientoAfter(
                        Long mascotaId,
                        Long vacunaId,
                        LocalDate fecha);

        List<Vacunacion> findByMascotaIdAndFechaVencimientoBefore(
                        Long mascotaId,
                        LocalDate fecha);

        List<Vacunacion> findByMascotaIdAndFechaVencimientoBetween(
                        Long mascotaId,
                        LocalDate desde,
                        LocalDate hasta);
        @Query("""
        SELECT v FROM Vacunacion v
        WHERE v.mascota.id = :mascotaId
          AND v.fechaVencimiento < :hoy
          AND NOT EXISTS (
                SELECT 1 FROM Vacunacion v2
                WHERE v2.mascota.id = :mascotaId
                  AND v2.vacuna.id = v.vacuna.id
                  AND v2.fechaVencimiento > v.fechaVencimiento)
        ORDER BY v.fechaVencimiento
        """)
        List<Vacunacion> findVencidasSinRenovar(
                @Param("mascotaId") Long mascotaId,
                @Param("hoy") LocalDate hoy);
}
