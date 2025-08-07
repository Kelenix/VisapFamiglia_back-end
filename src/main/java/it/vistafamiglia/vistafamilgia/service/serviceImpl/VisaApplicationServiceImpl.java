package it.vistafamiglia.vistafamilgia.service.serviceImpl;

import it.vistafamiglia.vistafamilgia.entity.VisaApplication;
import it.vistafamiglia.vistafamilgia.repository.VisaApplicationRepository;
import it.vistafamiglia.vistafamilgia.service.VisaApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VisaApplicationServiceImpl implements VisaApplicationService {

    private final VisaApplicationRepository visaApplicationRepository;

    @Autowired
    public VisaApplicationServiceImpl(VisaApplicationRepository visaApplicationRepository) {
        this.visaApplicationRepository = visaApplicationRepository;
    }

    @Override
    public VisaApplication createVisaApplication(VisaApplication visaApplication) {
        //
        return visaApplicationRepository.save(visaApplication);
    }

    @Override
    public VisaApplication updateVisaApplication(Long id, VisaApplication visaApplication) {
        Optional<VisaApplication> existing = visaApplicationRepository.findById(id);
        if (existing.isPresent()) {
            VisaApplication visa = existing.get();
            // Ajoute les autres champs à mettre à jour
            return visaApplicationRepository.save(visa);
        }
        throw new RuntimeException("VisaApplication not found with ID: " + id);

    }

    @Override
    public Optional<VisaApplication> getVisaApplicationById(Long id) {
        return visaApplicationRepository.findById(id);
    }

    @Override
    public List<VisaApplication> getVisaApplicationByUserId(Long userId) {
        return visaApplicationRepository.findByUserId(userId);
    }

    @Override
    public void deleteVisaApplication(Long id) {
        visaApplicationRepository.deleteById(id);
    }
}
