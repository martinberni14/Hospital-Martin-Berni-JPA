package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.example.entidades.CitaEntity;
import org.example.entidades.MedicoEntity;
import org.example.entidades.PacienteEntity;
import org.example.entidades.SalaEntity;
import org.example.enums.EstadoCita;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio definitivo para la entidad CitaEntity.
 * Encapsula todas las consultas JPQL, separando la lógica de acceso a datos
 * de la lógica de negocio.
 */
public class CitaRepository {

    private final EntityManager em;

    /**
     * Constructor que inyecta el EntityManager para poder realizar las consultas.
     * @param em El EntityManager proporcionado por el factory.
     */
    public CitaRepository(EntityManager em) {
        this.em = em;
    }

    // --- MÉTODOS DE BÚSQUEDA GENERAL ---

    /**
     * Recupera todas las citas de la base de datos.
     * @return Una lista con todas las CitaEntity.
     */
    public List<CitaEntity> findAll() {
        TypedQuery<CitaEntity> query = em.createQuery("SELECT c FROM CitaEntity c", CitaEntity.class);
        return query.getResultList();
    }

    /**
     * Busca todas las citas de un paciente específico, ordenadas por fecha descendente.
     * @param paciente El PacienteEntity por el cual filtrar.
     * @return Una lista de CitaEntity.
     */
    public List<CitaEntity> findByPaciente(PacienteEntity paciente) {
        TypedQuery<CitaEntity> query = em.createQuery(
                "SELECT c FROM CitaEntity c WHERE c.paciente = :paciente ORDER BY c.fechaHora DESC", CitaEntity.class);
        query.setParameter("paciente", paciente);
        return query.getResultList();
    }

    /**
     * Busca todas las citas de un médico específico, ordenadas por fecha descendente.
     * @param medico El MedicoEntity por el cual filtrar.
     * @return Una lista de CitaEntity.
     */
    public List<CitaEntity> findByMedico(MedicoEntity medico) {
        TypedQuery<CitaEntity> query = em.createQuery(
                "SELECT c FROM CitaEntity c WHERE c.medico = :medico ORDER BY c.fechaHora DESC", CitaEntity.class);
        query.setParameter("medico", medico);
        return query.getResultList();
    }

    /**
     * Busca todas las citas en una sala específica, ordenadas por fecha descendente.
     * @param sala La SalaEntity por la cual filtrar.
     * @return Una lista de CitaEntity.
     */
    public List<CitaEntity> findBySala(SalaEntity sala) {
        TypedQuery<CitaEntity> query = em.createQuery(
                "SELECT c FROM CitaEntity c WHERE c.sala = :sala ORDER BY c.fechaHora DESC", CitaEntity.class);
        query.setParameter("sala", sala);
        return query.getResultList();
    }

    // --- MÉTODOS PARA VALIDACIÓN DE DISPONIBILIDAD ---

    /**
     * Busca citas conflictivas para un médico en un rango de tiempo específico.
     * @param medico El médico a verificar.
     * @param inicio Rango de inicio para la búsqueda.
     * @param fin Rango de fin para la búsqueda.
     * @return Lista de citas que entran en conflicto.
     */
    public List<CitaEntity> findCitasConflictivasParaMedico(MedicoEntity medico, LocalDateTime inicio, LocalDateTime fin) {
        TypedQuery<CitaEntity> query = em.createQuery(
                "SELECT c FROM CitaEntity c WHERE c.medico = :medico AND c.fechaHora BETWEEN :inicio AND :fin", CitaEntity.class);
        query.setParameter("medico", medico);
        query.setParameter("inicio", inicio);
        query.setParameter("fin", fin);
        return query.getResultList();
    }

    /**
     * Busca citas conflictivas para una sala en un rango de tiempo específico.
     * @param sala La sala a verificar.
     * @param inicio Rango de inicio para la búsqueda.
     * @param fin Rango de fin para la búsqueda.
     * @return Lista de citas que entran en conflicto.
     */
    public List<CitaEntity> findCitasConflictivasParaSala(SalaEntity sala, LocalDateTime inicio, LocalDateTime fin) {
        TypedQuery<CitaEntity> query = em.createQuery(
                "SELECT c FROM CitaEntity c WHERE c.sala = :sala AND c.fechaHora BETWEEN :inicio AND :fin", CitaEntity.class);
        query.setParameter("sala", sala);
        query.setParameter("inicio", inicio);
        query.setParameter("fin", fin);
        return query.getResultList();
    }

    // --- MÉTODOS DE AGREGACIÓN (ESTADÍSTICAS) ---

    /**
     * Cuenta el número total de citas que se encuentran en un estado específico.
     * @param estado El EstadoCita por el cual filtrar.
     * @return El número total (Long) de citas encontradas.
     */
    public Long countCitasByEstado(EstadoCita estado) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(c) FROM CitaEntity c WHERE c.estado = :estado", Long.class);
        query.setParameter("estado", estado);
        return query.getSingleResult();
    }
}