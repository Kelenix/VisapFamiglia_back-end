package it.vistafamiglia.vistafamilgia.controller;

import it.vistafamiglia.vistafamilgia.entity.VisaApplication;
import it.vistafamiglia.vistafamilgia.service.VisaApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visa-applications")
public class VisaApplicationController {

    @Autowired
    private final VisaApplicationService visaService;

    @Autowired
    public VisaApplicationController(VisaApplicationService visaService) {
        this.visaService = visaService;
    }

    @PostMapping
    public ResponseEntity<VisaApplication> create(@RequestBody VisaApplication visa) {
        VisaApplication created = visaService.createVisaApplication(visa);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<VisaApplication>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(visaService.getVisaApplicationByUserId(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VisaApplication> update(@PathVariable Long id, @RequestBody VisaApplication visa) {
        return ResponseEntity.ok(visaService.updateVisaApplication(id, visa));
    }


    @GetMapping("/visa")
    public String visa(){
        return "Visa validé avec succè";
    }
}
