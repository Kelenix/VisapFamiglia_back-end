import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';

interface TickerItem {
  text: string;
  url:  string;
}

@Component({
  selector: 'app-news-ticker',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './news-ticker.html',
  styleUrl: './news-ticker.css'
})
export class NewsTickerComponent implements OnInit, OnDestroy {

  visible    = true;
  badgeText  = 'ACTU FLASH';
  badgeColor = '#f59e0b';
  items: TickerItem[] = [];

  currentIndex = 0;
  animating    = false;
  private interval?: ReturnType<typeof setInterval>;

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit() {
    this.http.get<Record<string, string>>(`${environment.apiUrl}/reference/site-config/ticker`)
      .subscribe({
        next: (config) => {
          this.visible    = config['ticker.visible']     !== 'false';
          this.badgeText  = config['ticker.badge.text']  || this.badgeText;
          this.badgeColor = config['ticker.badge.color'] || this.badgeColor;

          const loaded: TickerItem[] = [];
          for (let i = 1; i <= 10; i++) {
            const text = config[`ticker.item.${i}.text`];
            const url  = config[`ticker.item.${i}.url`] || '';
            if (text?.trim()) loaded.push({ text, url });
          }
          this.items = loaded.length
            ? loaded
            : [{ text: 'Bienvenue sur VisApp Famiglia', url: '' }];
          this.startRotation();
        },
        error: () => {
          this.items = [{ text: 'Bienvenue sur VisApp Famiglia', url: '' }];
          this.startRotation();
        }
      });
  }

  ngOnDestroy() {
    if (this.interval) clearInterval(this.interval);
  }

  private startRotation() {
    if (this.items.length <= 1) return;
    this.interval = setInterval(() => this.next(), 5000);
  }

  next() {
    this.animating = true;
    setTimeout(() => {
      this.currentIndex = (this.currentIndex + 1) % this.items.length;
      this.animating    = false;
    }, 350);
  }

  goTo(index: number, event: Event) {
    event.stopPropagation();
    if (index === this.currentIndex) return;
    this.animating = true;
    setTimeout(() => {
      this.currentIndex = index;
      this.animating    = false;
    }, 350);
    if (this.interval) { clearInterval(this.interval); this.startRotation(); }
  }

  navigate() {
    const url = this.current.url?.trim();
    if (!url) return;

    if (url.startsWith('http://') || url.startsWith('https://')) {
      window.open(url, '_blank', 'noopener,noreferrer');
    } else {
      this.router.navigateByUrl(url);
    }
  }

  get current(): TickerItem {
    return this.items[this.currentIndex] ?? { text: '', url: '' };
  }

  get hasLink(): boolean {
    return !!this.current.url?.trim();
  }
}
