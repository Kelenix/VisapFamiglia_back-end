package it.vistafamiglia.vistafamilgia.student.repository;

import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {
    Optional<StudentProfile> findByUser(User user);
}
