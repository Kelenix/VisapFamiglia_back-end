package it.vistafamiglia.vistafamilgia.dto;

import it.vistafamiglia.vistafamilgia.entity.VisaApplicationStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VisaApplicationDTO {
    private Long id;
    private String countryOfSubmission;
    private boolean languageCertificateProvided;
    private VisaApplicationStatus status;
    private Long userId;
    private LocalDate submittedAt;

}
