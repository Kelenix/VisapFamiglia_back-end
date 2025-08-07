package it.vistafamiglia.vistafamilgia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visa-applications")
public class VisaApplicationController {

    private final

    @GetMapping("/visa")
    public String visa(){
        return "Visa validé avec succè";
    }
}
