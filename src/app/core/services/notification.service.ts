import { Injectable, signal, computed } from '@angular/core';

export type NotificationSeverity = 'error' | 'warning' | 'success' | 'info';

export interface NotificationItem {
  id: string;
  rubrique: string;
  label: string;
  route: string;
  severity: NotificationSeverity;
  message: string;
  timestamp: string;
  read: boolean;
}

export interface NotificationGroup {
  rubrique: string;
  notifications: NotificationItem[];
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly _notifications = signal<NotificationItem[]>([
    {
      id: 'notif-1',
      rubrique: 'Trafic marchandises',
      label: 'Hydrocarbures manquants',
      route: '/marchandises/hydrocarbures',
      severity: 'error',
      message: 'Validation échouée : valeurs obligatoires manquantes.',
      timestamp: 'Il y a 10 min',
      read: false,
    },
    {
      id: 'notif-2',
      rubrique: 'Trafic conteneurs',
      label: 'Importations non importées',
      route: '/conteneurs/par-pays',
      severity: 'warning',
      message: 'Les données du mois courant n’ont pas encore été importées.',
      timestamp: 'Il y a 30 min',
      read: false,
    },
    {
      id: 'notif-3',
      rubrique: 'Indicateurs de rendement',
      label: 'Données Safina chargées',
      route: '/kpis/attente-rade',
      severity: 'success',
      message: 'Les indicateurs de rendement ont été synchronisés avec Safina.',
      timestamp: 'Il y a 1 h',
      read: false,
    },
    {
      id: 'notif-4',
      rubrique: 'Trafic navires',
      label: 'Nouvelle escale',
      route: '/navires/par-escale',
      severity: 'info',
      message: 'Un nouveau navire a été enregistré en escale.',
      timestamp: 'Il y a 2 h',
      read: false,
    },
  ]);

  panelOpen = signal(false);

  notifications = computed(() => this._notifications());
  unreadCount = computed(() => this._notifications().filter(n => !n.read).length);
  groupedNotifications = computed<NotificationGroup[]>(() => {
    const groups: Record<string, NotificationGroup> = {};
    for (const notification of this._notifications()) {
      if (!groups[notification.rubrique]) {
        groups[notification.rubrique] = {
          rubrique: notification.rubrique,
          notifications: [],
        };
      }
      groups[notification.rubrique].notifications.push(notification);
    }
    return Object.values(groups);
  });

  togglePanel(): void {
    this.panelOpen.update(open => !open);
  }

  openPanel(): void {
    this.panelOpen.set(true);
  }

  closePanel(): void {
    this.panelOpen.set(false);
  }

  markAsRead(id: string): void {
    this._notifications.update(items =>
      items.map(item => item.id === id ? { ...item, read: true } : item)
    );
  }

  clearAll(): void {
    this._notifications.set([]);
  }

  notify(severity: NotificationSeverity, message: string, rubrique = 'Système'): void {
    const now = new Date().toISOString();
    const note = {
      id: `notif-${Date.now()}`,
      rubrique,
      label: message,
      route: '/dashboard',
      severity,
      message,
      timestamp: now,
      read: false,
    };
    this._notifications.update(items => [note, ...items]);
  }
}
