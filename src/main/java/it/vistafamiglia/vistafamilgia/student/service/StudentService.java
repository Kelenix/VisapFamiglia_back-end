package it.vistafamiglia.vistafamilgia.student.service;

import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import it.vistafamiglia.vistafamilgia.student.repository.StudentProfileRepository;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentProfileRepository repository;


    @Transactional(readOnly = true)
    public StudentProfile getByUser(User user) {
        return repository.findByUser(user).orElse(null);
    }

    @Transactional
    public StudentProfile upsert(User user, LocalDate birthDate, String birthCountry, String visaSubmissionCountry) {
        StudentProfile profile = repository.findByUser(user).orElseGet(() -> StudentProfile.builder().user(user).build());
        profile.setBirthDate(birthDate);
        profile.setBirthCountry(birthCountry);
        profile.setVisaSubmissionCountry(visaSubmissionCountry);
        return repository.save(profile);
    }

}
