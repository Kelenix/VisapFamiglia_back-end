import { Injectable, OnDestroy } from '@angular/core';
import { BehaviorSubject, Subject } from 'rxjs';
import { AuthService } from './auth.service';
import { NotificationService } from './notification.service';
import { environment } from '../../environments/environment';

export interface RealtimeNotification {
  id:        string;
  title:     string;
  message:   string;
  type:      string;
  isRead:    boolean;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class SseNotificationService implements OnDestroy {

  private eventSource?: EventSource;
  private reconnectTimer?: ReturnType<typeof setTimeout>;

  /** Nombre de notifications non lues (badge navbar). */
  unreadCount$ = new BehaviorSubject<number>(0);

  /** Émet chaque nouvelle notification reçue via SSE. */
  newNotification$ = new Subject<RealtimeNotification>();

  constructor(
    private authService: AuthService,
    private notificationService: NotificationService
  ) {
    // Se connecter/déconnecter automatiquement selon l'état d'auth
    this.authService.currentUser$.subscribe(user => {
      if (user) {
        this.connect();
        this.refreshCount();
      } else {
        this.disconnect();
        this.unreadCount$.next(0);
      }
    });
  }

  /** Ouvre la connexion SSE. */
  connect() {
    if (this.eventSource) return; // déjà connecté

    const url = `${environment.apiUrl}/notifications/stream`;
    this.eventSource = new EventSource(url, { withCredentials: true });

    this.eventSource.addEventListener('notification', (event: MessageEvent) => {
      try {
        const notif: RealtimeNotification = JSON.parse(event.data);
        this.newNotification$.next(notif);
        this.unreadCount$.next(this.unreadCount$.value + 1);
      } catch { /* JSON malformé — ignorer */ }
    });

    this.eventSource.addEventListener('connected', () => {
      console.debug('SSE notifications connecté');
    });

    // heartbeat : ne rien faire, juste garder la connexion vivante
    this.eventSource.addEventListener('heartbeat', () => {});

    this.eventSource.onerror = () => {
      this.closeSource();
      // Reconnexion automatique après 10s
      this.reconnectTimer = setTimeout(() => {
        if (this.authService.isAuthenticated()) this.connect();
      }, 10_000);
    };
  }

  /** Ferme la connexion SSE. */
  disconnect() {
    if (this.reconnectTimer) { clearTimeout(this.reconnectTimer); }
    this.closeSource();
  }

  /** Charge le compteur de notifications non lues depuis l'API REST. */
  refreshCount() {
    this.notificationService.getUnreadCount().subscribe({
      next: (data: any) => {
        const count = typeof data === 'number' ? data
          : (data?.count ?? data?.unreadCount ?? 0);
        this.unreadCount$.next(count);
      },
      error: () => {}
    });
  }

  /** Décrémente le badge quand l'utilisateur marque une notification comme lue. */
  decrementCount(by = 1) {
    this.unreadCount$.next(Math.max(0, this.unreadCount$.value - by));
  }

  resetCount() { this.unreadCount$.next(0); }

  private closeSource() {
    if (this.eventSource) {
      this.eventSource.close();
      this.eventSource = undefined;
    }
  }

  ngOnDestroy() { this.disconnect(); }
}
