package mx.edu.utez.parkalertapi.repository;

import mx.edu.utez.parkalertapi.entity.PasswordResetCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetCodeRepository extends JpaRepository<PasswordResetCode, Long> {

    Optional<PasswordResetCode> findByEmail(String email);

    void deleteByEmail(String email);
}
