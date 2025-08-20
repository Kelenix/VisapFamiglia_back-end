package it.vistafamiglia.vistafamilgia.student.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.vistafamiglia.vistafamilgia.student.dto.StudentProfileDto;
import it.vistafamiglia.vistafamilgia.student.mapper.StudentProfileMapper;
import it.vistafamiglia.vistafamilgia.student.service.StudentService;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/")
@RequiredArgsConstructor
@Tag(name = "Student Profile", description = "Endpoints pour la gestion des profils étudiants")
public class StudentController {
    private final StudentService studentService;
    private final StudentProfileMapper mapper;

    @GetMapping("/profile")
    @Operation(summary = "Profil étudiant", description = "Récupère le profil étudiant de l'utilisateur connecté")
    public ResponseEntity<StudentProfileDto> getProfile(@AuthenticationPrincipal User user) {
        var p = studentService.getByUser(user);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(mapper.toDto(p));
    }

}


