package org.example;

import org.example.Service.CitaService;
import org.example.controller.CitaController;
import org.example.embedded.Matricula;
import org.example.enums.Especialidad;
import org.example.enums.EstadoCita;
import org.example.enums.TipoDeSangre;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import org.example.entidades.*;
import org.example.repository.CitaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hospital-persistence-unit");
        EntityManager em = emf.createEntityManager();

        CitaRepository citaRepository = new CitaRepository(em);
        CitaService citaService = new CitaController(citaRepository);

        System.out.println("--- INICIALIZANDO SISTEMA DE GESTIÓN HOSPITALARIA ---");
        try {
            em.getTransaction().begin();

            HospitalEntity hospitalEntity = HospitalEntity.builder()
                    .nombre("Hospital San Bartolomé del Valle")
                    .direccion("Avenida Libertad 1432")
                    .telefono("2645123789")
                    .build();

            DepartamentoEntity cardiologia = new DepartamentoEntity("Cardiología", Especialidad.CARDIOLOGIA);
            DepartamentoEntity pediatria = new DepartamentoEntity("Pediatría Infantil", Especialidad.PEDIATRIA);
            DepartamentoEntity traumatologia = new DepartamentoEntity("Traumatología y Ortopedia", Especialidad.TRAUMATOLOGIA);
            hospitalEntity.agregarDepartamento(cardiologia);
            hospitalEntity.agregarDepartamento(pediatria);
            hospitalEntity.agregarDepartamento(traumatologia);

            SalaEntity salaCardio1 = cardiologia.crearSala("C-210", "Consultorio");
            SalaEntity salaPedia1 = pediatria.crearSala("P-405", "Consultorio");
            SalaEntity salaTrauma1 = traumatologia.crearSala("T-803", "Sala de Yesos");

            MedicoEntity medicoCardiologo = MedicoEntity.builder()
                    .nombre("Marcos").apellido("Torres").dni("30111222").fehchaNacimiento(LocalDate.of(1979, 4, 3))
                    .especialidadMedico(Especialidad.CARDIOLOGIA).matricula(new Matricula("MP-98765"))
                    .tipoDeSangre(TipoDeSangre.O_POSITIVO)
                    .build();
            cardiologia.agregarMedico(medicoCardiologo);

            MedicoEntity medicoPediatra = MedicoEntity.builder()
                    .nombre("Lucía").apellido("Díaz").dni("30222333").fehchaNacimiento(LocalDate.of(1987, 9, 12))
                    .especialidadMedico(Especialidad.PEDIATRIA).matricula(new Matricula("MP-11223"))
                    .build();
            pediatria.agregarMedico(medicoPediatra);

            MedicoEntity medicoTraumatologo = MedicoEntity.builder()
                    .nombre("Federico").apellido("Iglesias").dni("30333444").fehchaNacimiento(LocalDate.of(1972, 1, 28))
                    .especialidadMedico(Especialidad.TRAUMATOLOGIA).matricula(new Matricula("MP-55678"))
                    .build();
            traumatologia.agregarMedico(medicoTraumatologo);


            PacienteEntity paciente1 = PacienteEntity.builder()
                    .nombre("Sofía")
                    .direccion("Pasaje Olivares 78")
                    .telefono("2617778899")
                    .dni("40999888")
                    .fehchaNacimiento(LocalDate.of(2006, 2, 14))
                    .apellido("Ramos")
                    .build();

            PacienteEntity paciente2 = PacienteEntity.builder()
                    .nombre("Matías").apellido("González").dni("41122334").fehchaNacimiento(LocalDate.of(2013, 7, 30))
                    .telefono("2616664455").build();

            PacienteEntity paciente3 = PacienteEntity.builder()
                    .nombre("Valentina").apellido("Suárez").dni("41233445").fehchaNacimiento(LocalDate.of(1990, 12, 5))
                    .telefono("2614443322").build();


            hospitalEntity.agregarPaciente(paciente1);
            hospitalEntity.agregarPaciente(paciente2);
            hospitalEntity.agregarPaciente(paciente3);

            em.persist(hospitalEntity);
            em.persist(cardiologia);
            em.persist(traumatologia);
            em.persist(pediatria);

            em.getTransaction().commit();
            System.out.println("... Datos iniciales guardados en la base de datos.");

            System.out.println("\n Programando citas...");

            em.getTransaction().begin();
            CitaEntity cita1 = null, cita2 = null, cita3 = null;

            try {
                cita1 = citaService.programarCita(paciente1, medicoCardiologo, salaCardio1, LocalDateTime.now().plusDays(5).withHour(10), new BigDecimal(72000));
                em.persist(cita1);
                System.out.println("Cita 1 programada con exito");

                cita2 = citaService.programarCita(paciente2, medicoPediatra, salaPedia1,
                        LocalDateTime.now().plusDays(7).withHour(11), new BigDecimal("3500.00"));
                em.persist(cita2);
                System.out.println("... Cita de pediatría programada con éxito.");

                cita3 = citaService.programarCita(paciente3, medicoTraumatologo, salaTrauma1,
                        LocalDateTime.now().plusDays(10).withHour(9), new BigDecimal("8900.00"));
                em.persist(cita3);

                System.out.println("... Cita de traumatología programada con éxito.");
            } catch (Exception e) {
                System.err.println("Error al programar cita: " + e.getMessage());
            }

            em.getTransaction().commit();
            //Consultas JPQL
            System.out.println("\n Realizando consultas JPQL...");

            // Médicos por especialidad
            System.out.println("\n--- Médicos de Cardiología ---");
            TypedQuery<MedicoEntity> medicosQuery = em.createQuery("SELECT m FROM MedicoEntity m WHERE m.especialidadMedico = :esp", MedicoEntity.class);
            medicosQuery.setParameter("esp", Especialidad.CARDIOLOGIA);
            medicosQuery.getResultList().forEach(m -> System.out.println("  - " + m.getNombre() + " (Matrícula: " + m.getMatricula().getValue() + ")"));

            // Todos los pacientes
            System.out.println("\n--- Lista de Pacientes ---");
            em.createQuery("SELECT p FROM PacienteEntity p", PacienteEntity.class)
                    .getResultList().forEach(p -> System.out.println("  - " + p.getNombre() + " (DNI: " + p.getDni() + ")"));

            if(cita1 != null){

                em.getTransaction().begin();
                cita1.setEstado(EstadoCita.CANCELADA);
                em.merge(cita1);
                em.getTransaction().commit();
                System.out.println("... Cita ID " + cita1.getId() + " marcada como Cancelada.");
            }
            System.out.println("\n Calculando estadísticas...");

            // Citas por estado
            Long citasCompletadas = citaRepository.countCitasByEstado(EstadoCita.COMPLETADA);
            System.out.println("  - Total de citas completadas: " + citasCompletadas);

            Long citasProgramadas = citaRepository.countCitasByEstado(EstadoCita.PROGRAMADA);
            System.out.println("  - Total de citas programadas: " + citasProgramadas);

            // Total de pacientes
            Long totalPacientes = em.createQuery("SELECT COUNT(p) FROM PacienteEntity p", Long.class).getSingleResult();
            System.out.println("  - Total de pacientes registrados: " + totalPacientes);

            System.out.println("\n-------------------------------------------------");
            // Mensaje de éxito
            System.out.println("SISTEMA EJECUTADO EXITOSAMENTE");
            System.out.println("-------------------------------------------------");

        }   catch (Exception e){
            em.getTransaction().rollback();
            e.printStackTrace();
        }
        finally {
            em.close();
            emf.close();
        }
    }
}
