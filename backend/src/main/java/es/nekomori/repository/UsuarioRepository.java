package es.nekomori.repository;

import es.nekomori.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByNombreUsuario(String nombreUsuario);

    // Valores iniciales definidos en db/schema.sql; una mascota por usuario.
    @Modifying
    @Query(value = "INSERT INTO mascota (usuario_id, nombre) VALUES (:id, 'Neko')", nativeQuery = true)
    void crearMascotaInicial(@Param("id") Integer id);
}
