package it.vistafamiglia.vistafamilgia.service.serviceImpl;

import it.vistafamiglia.vistafamilgia.entity.VisaApplication;
import it.vistafamiglia.vistafamilgia.service.VisaApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VisaApplicationServiceImpl implements VisaApplicationService {
    @Override
    public VisaApplication createVisaApplication(VisaApplication visaApplication) {
        return null;
    }

    @Override
    public VisaApplication updateVisaApplication(Long id, VisaApplication visaApplication) {
        return null;
    }

    @Override
    public Optional<VisaApplication> getVisaApplicationById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<VisaApplication> getVisaApplicationByUserId(Long userId) {
        return List.of();
    }

    @Override
    public void deleteVisaApplication(Long id) {

    }
}
