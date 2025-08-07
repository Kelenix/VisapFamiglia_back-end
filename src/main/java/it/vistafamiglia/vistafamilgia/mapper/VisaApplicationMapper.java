package it.vistafamiglia.vistafamilgia.mapper;

import it.vistafamiglia.vistafamilgia.dto.VisaApplicationDTO;
import it.vistafamiglia.vistafamilgia.entity.User;
import it.vistafamiglia.vistafamilgia.entity.VisaApplication;

public class VisaApplicationMapper {

    public static VisaApplicationDTO toDTO(VisaApplication visaApp) {
        VisaApplicationDTO dto = new VisaApplicationDTO();
        dto.setId(visaApp.getId());
        dto.setStatus(visaApp.getStatus());
        return dto;
    }

    public static VisaApplication toEntity(VisaApplicationDTO dto, User user) {
        VisaApplication visaApp = new VisaApplication();
        visaApp.setId(dto.getId());
        return visaApp;
    }


}
