package it.vistafamiglia.vistafamilgia.service;

import it.vistafamiglia.vistafamilgia.entity.VisaApplication;
import java.util.List;
import java.util.Optional;

public interface VisaApplicationService {
    VisaApplication createVisaApplication(VisaApplication visaApplication);
    VisaApplication updateVisaApplication(Long id,VisaApplication visaApplication);
    Optional<VisaApplication> getVisaApplicationById(Long id);
    List<VisaApplication> getVisaApplicationByUserId(Long userId);
    void deleteVisaApplication(Long id);
}
