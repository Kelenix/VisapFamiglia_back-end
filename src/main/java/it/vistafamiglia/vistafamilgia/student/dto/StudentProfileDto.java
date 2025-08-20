package it.vistafamiglia.vistafamilgia.student.dto;

import java.time.LocalDate;
import java.util.UUID;

public record StudentProfileDto(
        UUID id,
        LocalDate birthDate,
        String birthCountry,
        String visaSubmissionCountry,
        boolean minor
) {}
