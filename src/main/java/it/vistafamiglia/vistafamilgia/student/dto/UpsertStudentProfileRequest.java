package it.vistafamiglia.vistafamilgia.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class UpsertStudentProfileRequest {
    @NotNull
    private LocalDate birthDate;
    @NotBlank
    private String birthCountry;
    @NotBlank
    private String visaSubmissionCountry;

}
