// Topbar component with logout button
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { PORTS } from '../../core/models/user.model';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <header class="topbar">
      <div class="topbar-left">
        <span class="page-title">{{ titre }}</span>
      </div>

      <div class="topbar-right">
        <div class="notification-wrapper" [class.open]="notificationService.panelOpen()">
          <button class="bell-btn" type="button" (click)="notificationService.togglePanel()" aria-label="Notifications">
            <span class="bell-icon">🔔</span>
            <span class="badge" *ngIf="notificationService.unreadCount() > 0">{{ notificationService.unreadCount() }}</span>
          </button>

          <div class="notification-panel" *ngIf="notificationService.panelOpen()">
            <div class="panel-header">
              <div>
                <div class="panel-title">Notifications</div>
                <div class="panel-subtitle">Alertes récentes par rubrique</div>
              </div>
              <button class="clear-btn" type="button" (click)="notificationService.clearAll()">Tout effacer</button>
            </div>

            <div class="notification-groups">
              <section class="group" *ngFor="let group of notificationService.groupedNotifications()">
                <div class="group-title">{{ group.rubrique }}</div>
                <div class="group-items">
                  <a
                    class="notification-item"
                    *ngFor="let note of group.notifications"
                    [routerLink]="note.route"
                    (click)="notificationService.markAsRead(note.id)"
                  >
                    <span class="severity-dot" [class.error]="note.severity === 'error'" [class.warning]="note.severity === 'warning'" [class.success]="note.severity === 'success'" [class.info]="note.severity === 'info'"></span>
                    <div class="item-content">
                      <div class="item-label">{{ note.label }}</div>
                      <div class="item-message">{{ note.message }}</div>
                    </div>
                    <span class="item-time">{{ note.timestamp }}</span>
                  </a>
                </div>
              </section>

              <div class="empty-state" *ngIf="notificationService.notifications().length === 0">
                Aucune notification disponible.
              </div>
            </div>
          </div>
        </div>

        <ng-container *ngIf="authService.isAdmin(); else userPort">
          <select class="port-select" [(ngModel)]="portSelectionne" (change)="onPortChange()">
            <option [ngValue]="null">Tous les ports</option>
            <option *ngFor="let p of ports" [ngValue]="p.code">{{ p.nom }}</option>
          </select>
        </ng-container>
        <ng-template #userPort>
          <span class="port-badge">{{ authService.currentUser()?.portNom }}</span>
        </ng-template>

        <select class="annee-select" [(ngModel)]="anneeSelectionnee" (change)="onAnneeChange()">
          <option *ngFor="let a of annees" [ngValue]="a">{{ a }}</option>
        </select>

        <button class="btn-logout" (click)="logout()" title="Déconnexion">
          🚪
        </button>
      </div>
    </header>
  `,
  styles: [`
    .topbar {
      display: flex; align-items: center; justify-content: space-between;
      padding: 12px 24px; background: #fff;
      border-bottom: 1px solid #e8ecf0; flex-shrink: 0; height: 56px;
      position: relative;
      z-index: 1;
    }
    .page-title { font-size: 15px; font-weight: 600; color: #1a1a2e; }
    .topbar-right { display: flex; align-items: center; gap: 10px; }

    .notification-wrapper { position: relative; }
    .bell-btn {
      position: relative; width: 42px; height: 42px; border-radius: 12px;
      border: 1px solid #e2e8f0; background: #f8fafc; display: inline-flex;
      align-items: center; justify-content: center; cursor: pointer; transition: background 0.2s;
    }
    .bell-btn:hover { background: #eef2ff; }
    .bell-icon { font-size: 18px; }
    .badge {
      position: absolute; top: 6px; right: 6px;
      min-width: 18px; height: 18px; padding: 0 5px;
      border-radius: 999px; background: #dc2626; color: #fff;
      font-size: 10px; font-weight: 700; display: inline-flex;
      align-items: center; justify-content: center;
    }

    .notification-panel {
      position: absolute; right: 0; top: 52px; width: min(420px, calc(100vw - 24px));
      background: #ffffff; border: 1px solid rgba(15, 23, 42, 0.08);
      border-radius: 18px; box-shadow: 0 24px 80px rgba(15, 23, 42, 0.12);
      padding: 18px; margin-top: 8px; max-height: 520px; overflow: hidden;
      display: flex; flex-direction: column;
    }
    .panel-header { display: flex; align-items: flex-start; justify-content: space-between; gap: 18px; margin-bottom: 14px; }
    .panel-title { font-size: 14px; font-weight: 700; color: #0f172a; }
    .panel-subtitle { font-size: 12px; color: #64748b; margin-top: 4px; }
    .clear-btn {
      border: none; background: transparent; color: #2563eb; cursor: pointer;
      font-size: 12px; font-weight: 600; padding: 4px 8px; border-radius: 10px;
    }
    .clear-btn:hover { background: rgba(37, 99, 235, 0.08); }

    .notification-groups { overflow-y: auto; padding-right: 4px; }
    .group { margin-bottom: 14px; }
    .group-title { font-size: 12px; font-weight: 700; color: #334155; margin-bottom: 8px; text-transform: uppercase; letter-spacing: 0.08em; }
    .group-items { display: grid; gap: 10px; }

    .notification-item {
      display: flex; align-items: flex-start; gap: 10px;
      padding: 12px 14px; border-radius: 16px; text-decoration: none;
      background: #f8fafc; color: #0f172a; transition: background 0.2s;
    }
    .notification-item:hover { background: #e2e8f0; }

    .severity-dot { width: 10px; height: 10px; border-radius: 999px; margin-top: 6px; flex-shrink: 0; }
    .severity-dot.error { background: #dc2626; }
    .severity-dot.warning { background: #f59e0b; }
    .severity-dot.success { background: #16a34a; }
    .severity-dot.info { background: #2563eb; }

    .item-content { flex: 1; min-width: 0; }
    .item-label { font-size: 13px; font-weight: 700; color: #0f172a; }
    .item-message { font-size: 12px; color: #475569; margin-top: 4px; line-height: 1.4; }
    .item-time { font-size: 11px; color: #94a3b8; white-space: nowrap; margin-top: 4px; }

    .empty-state { padding: 16px 0; text-align: center; color: #64748b; font-size: 12px; }

    .port-select, .annee-select {
      padding: 6px 10px; border: 1px solid #ddd; border-radius: 8px;
      font-size: 13px; color: #333; background: #f8f9fa; cursor: pointer;
      outline: none;
    }
    .port-select:focus, .annee-select:focus { border-color: #185FA5; }
    .port-badge {
      padding: 5px 12px; background: #EBF4FF; color: #185FA5;
      border-radius: 20px; font-size: 12px; font-weight: 500;
    }
    .btn-logout {
      width: 42px; height: 42px; border-radius: 12px;
      border: 1px solid #e2e8f0; background: #fee2e2; color: #dc2626;
      display: inline-flex; align-items: center; justify-content: center;
      cursor: pointer; transition: background 0.2s; font-size: 18px;
    }
    .btn-logout:hover { background: #fecaca; }
  `]
})
export class TopbarComponent {
  @Input() titre = 'Tableau de bord';

  ports = PORTS;
  annees = [2025, 2024, 2023, 2022, 2021, 2020];
  portSelectionne: string | null = null;
  anneeSelectionnee = 2025;

  constructor(
    public authService: AuthService,
    public notificationService: NotificationService
  ) {}

  logout(): void {
    this.authService.logout();
  }

  onPortChange() {}
  onAnneeChange() {}
}
