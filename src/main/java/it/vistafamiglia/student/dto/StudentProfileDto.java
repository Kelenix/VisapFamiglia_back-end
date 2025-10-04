package it.vistafamiglia.student.dto;

import java.time.LocalDate;

public record StudentProfileDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String birthCountry,
        String visaSubmissionCountry,
        boolean minor,
        String currentStudyLevel,
        String preferredLanguage,
        String languageLevel,
        String phone,
        String address,
        String city,
        String countryOfResidence
) {}
