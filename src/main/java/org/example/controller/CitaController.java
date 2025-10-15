package org.example.controller;


import org.example.Service.CitaService;
import org.example.entidades.CitaEntity;
import org.example.entidades.MedicoEntity;
import org.example.entidades.PacienteEntity;
import org.example.entidades.SalaEntity;
import org.example.exeptions.CitaException;

import org.example.repository.CitaRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de gestión de citas.
 * Contiene la lógica de negocio para validar y crear citas.
 */
public class CitaController implements CitaService {

    private final CitaRepository citaRepository;
    private static final int HORAS_BUFFER = 2; // Buffer de disponibilidad

    public CitaController(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    @Override
    public CitaEntity programarCita(PacienteEntity paciente, MedicoEntity medico, SalaEntity sala,
                                    LocalDateTime fechaHora, BigDecimal costo) throws CitaException {

        // 1. Validación Temporal
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new CitaException("No se puede programar una cita en una fecha pasada.");
        }

        // 2. Validación Económica
        if (costo == null || costo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CitaException("El costo de la cita debe ser un valor positivo.");
        }

        // 3. Validación de Especialidad
        if (!medico.getEspecialidadMedico().equals(sala.getDepartamento().getEspecialidad())) {
            throw new CitaException("La especialidad del médico no coincide con la del departamento de la sala.");
        }

        // 4. Validación de Disponibilidad (usando los nuevos métodos privados)
        if (!esMedicoDisponible(medico, fechaHora)) {
            throw new CitaException("El médico no está disponible en el horario solicitado (conflicto a menos de " + HORAS_BUFFER + " horas).");
        }

        if (!esSalaDisponible(sala, fechaHora)) {
            throw new CitaException("La sala no está disponible en el horario solicitado (conflicto a menos de " + HORAS_BUFFER + " horas).");
        }

        // Si todas las validaciones pasan, se crea la entidad Cita
        return CitaEntity.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .build();
    }

    // --- MÉTODOS PRIVADOS DE VALIDACIÓN (Añadidos) ---

    /**
     * Verifica si un médico tiene disponibilidad para una nueva cita, considerando un buffer de tiempo.
     * @return true si el médico está disponible, false en caso contrario.
     */
    private boolean esMedicoDisponible(MedicoEntity medico, LocalDateTime fechaHora) {
        LocalDateTime inicioBuffer = fechaHora.minusHours(HORAS_BUFFER);
        LocalDateTime finBuffer = fechaHora.plusHours(HORAS_BUFFER);
        List<CitaEntity> conflictos = citaRepository.findCitasConflictivasParaMedico(medico, inicioBuffer, finBuffer);
        return conflictos.isEmpty();
    }

    /**
     * Verifica si una sala tiene disponibilidad para una nueva cita, considerando un buffer de tiempo.
     * @return true si la sala está disponible, false en caso contrario.
     */
    private boolean esSalaDisponible(SalaEntity sala, LocalDateTime fechaHora) {
        LocalDateTime inicioBuffer = fechaHora.minusHours(HORAS_BUFFER);
        LocalDateTime finBuffer = fechaHora.plusHours(HORAS_BUFFER);
        List<CitaEntity> conflictos = citaRepository.findCitasConflictivasParaSala(sala, inicioBuffer, finBuffer);
        return conflictos.isEmpty();
    }


    // --- IMPLEMENTACIÓN DE LOS OTROS MÉTODOS ---

    @Override
    public List<CitaEntity> getCitasPorPaciente(PacienteEntity paciente) {
        return citaRepository.findByPaciente(paciente);
    }

    @Override
    public List<CitaEntity> getCitasPorMedico(MedicoEntity medico) {
        return citaRepository.findByMedico(medico);
    }

    @Override
    public List<CitaEntity> getCitasPorSala(SalaEntity sala) {
        return citaRepository.findBySala(sala);
    }

    @Override
    public void guardarCitasEnCsv(String filename) throws IOException {
        List<CitaEntity> todasLasCitas = citaRepository.findAll();
        List<String> lineasCsv = todasLasCitas.stream()
                .map(CitaEntity::toCsvString)
                .collect(Collectors.toList());
        Path path = Paths.get(filename);
        Files.write(path, lineasCsv);
        System.out.println("Se guardaron " + lineasCsv.size() + " citas en el archivo " + filename);
    }

    @Override
    public List<CitaEntity> cargarCitasDesdeCsv(String filename, List<PacienteEntity> pacientes, List<MedicoEntity> medicos, List<SalaEntity> salas) throws IOException {
        Path path = Paths.get(filename);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<String> lineasCsv = Files.readAllLines(path);
        return lineasCsv.stream()
                .map(linea -> CitaEntity.fromCsvString(linea, pacientes, medicos, salas))
                .collect(Collectors.toList());
    }
}