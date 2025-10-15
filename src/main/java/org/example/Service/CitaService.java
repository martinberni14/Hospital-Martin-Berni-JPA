package org.example.Service;


import org.example.entidades.CitaEntity;
import org.example.entidades.MedicoEntity;
import org.example.entidades.PacienteEntity;
import org.example.entidades.SalaEntity;
import org.example.exeptions.CitaException;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


public interface CitaService {

    CitaEntity programarCita(PacienteEntity paciente, MedicoEntity medico, SalaEntity sala,
                             LocalDateTime fechaHora, BigDecimal costo) throws CitaException;

    List<CitaEntity> getCitasPorPaciente(PacienteEntity paciente);
    List<CitaEntity> getCitasPorMedico(MedicoEntity medico);
    List<CitaEntity> getCitasPorSala(SalaEntity sala);

    void guardarCitasEnCsv(String filename) throws IOException;
    List<CitaEntity> cargarCitasDesdeCsv(String filename, List<PacienteEntity> pacientes, List<MedicoEntity> medicos, List<SalaEntity> salas) throws IOException;
}