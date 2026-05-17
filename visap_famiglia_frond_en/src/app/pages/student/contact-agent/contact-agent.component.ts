import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Location } from '@angular/common';
import { CommonModule } from '@angular/common';
import { PremiumServicesComponent } from '../../../components/premium-services/premium-services.component';

@Component({
  selector: 'app-contact-agent',
  standalone: true,
  imports: [CommonModule, PremiumServicesComponent],
  templateUrl: './contact-agent.component.html',
  styleUrls: ['./contact-agent.component.css']
})
export class ContactAgentComponent implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit() {
    // Initialisation du composant
  }

  goBack() {
    this.location.back();
  }
}