import { Component } from '@angular/core';
import { HeaderComponent } from '../header/header';
import { HeroComponent } from '../hero/hero';
import { ServicesComponent } from '../services/services';
import { WhyChooseComponent } from '../why-choose/why-choose';
import { StatisticsComponent } from '../statistics/statistics';
import { TestimonialsComponent } from '../testimonials/testimonials';
import { FooterComponent } from '../footer/footer';

@Component({
  selector: 'app-home',
  imports: [
    HeaderComponent,
    HeroComponent,
    ServicesComponent,
    WhyChooseComponent,
    StatisticsComponent,
    TestimonialsComponent,
    FooterComponent
  ],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomeComponent {

}
