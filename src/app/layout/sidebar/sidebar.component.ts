import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

interface MenuItem {
  label: string;
  icon?: string;
  route?: string;
  children?: MenuItem[];
  adminOnly?: boolean;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLinkActive],
  template: `
    <aside class="sidebar">
      <div class="sidebar-logo">
        <span class="logo-anchor">⚓</span>
        <div>
          <div class="logo-title">STATISTIKA</div>
          <div class="logo-sub">OMMP</div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <a routerLink="/dashboard" routerLinkActive="active" class="nav-item">
          <span class="nav-icon">📊</span> Tableau de bord
        </a>

        <div class="nav-section-label">Rubriques statistiques</div>

        @for (item of menuItems; track item.label) {
          @if (!item.adminOnly || authService.isAdmin()) {
            @if (item.children) {
              <div class="nav-group">
                <button class="nav-item nav-group-btn"
                  (click)="toggle(menuKey(item))"
                  [class.open]="isOpen(menuKey(item))">
                  <span class="nav-icon">{{ item.icon }}</span>
                  {{ item.label }}
                  <span class="arrow">{{ isOpen(menuKey(item)) ? '▾' : '▸' }}</span>
                </button>
                @if (isOpen(menuKey(item))) {
                  <div class="sub-menu">
                    @for (child of item.children; track child.label) {
                      @if (child.children) {
                        <div class="nav-group sub-group">
                          <button class="sub-item nav-group-btn"
                            (click)="toggle(menuKey(child, item.label))"
                            [class.open]="isOpen(menuKey(child, item.label))">
                            {{ child.label }}
                            <span class="arrow">{{ isOpen(menuKey(child, item.label)) ? '▾' : '▸' }}</span>
                          </button>
                          @if (isOpen(menuKey(child, item.label))) {
                            <div class="sub-menu second-level">
                              @for (grand of child.children; track grand.label) {
                                <a [routerLink]="grand.route" routerLinkActive="active-sub" class="sub-item second-level-item">
                                  {{ grand.label }}
                                </a>
                              }
                            </div>
                          }
                        </div>
                      } @else {
                        <a [routerLink]="child.route" routerLinkActive="active-sub" class="sub-item">
                          {{ child.label }}
                        </a>
                      }
                    }
                  </div>
                }
              </div>
            } @else {
              <a [routerLink]="item.route" routerLinkActive="active" class="nav-item">
                <span class="nav-icon">{{ item.icon }}</span> {{ item.label }}
              </a>
            }
          }
        }
      </nav>

      <div class="sidebar-footer">
        <div class="user-block">
          <div class="user-avatar">{{ getUserInitiales() }}</div>
          <div class="user-info">
            <div class="user-name">{{ authService.currentUser()?.nom }}</div>
            <div class="user-port">{{ authService.currentUser()?.portNom }}</div>
          </div>
          <button class="logout-btn" (click)="authService.logout()" title="Se déconnecter">⏻</button>
        </div>
      </div>
    </aside>
  `,
  styles: [`
    .sidebar {
      width: 248px; min-width: 248px; height: 100vh;
      background: #1a1a2e; display: flex; flex-direction: column;
      overflow-y: auto; flex-shrink: 0;
    }
    .sidebar-logo {
      display: flex; align-items: center; gap: 12px;
      padding: 18px 16px; border-bottom: 1px solid rgba(255,255,255,0.08);
    }
    .logo-anchor { font-size: 24px; }
    .logo-title { font-size: 15px; font-weight: 600; color: #fff; letter-spacing: 1px; }
    .logo-sub { font-size: 10px; color: rgba(255,255,255,0.4); }
    .sidebar-nav { flex: 1; padding: 10px 8px; overflow-y: auto; }
    .nav-section-label {
      font-size: 10px; color: rgba(255,255,255,0.3);
      text-transform: uppercase; letter-spacing: 1px;
      padding: 14px 10px 4px;
    }
    .nav-item {
      display: flex; align-items: center; gap: 10px;
      padding: 9px 10px; border-radius: 8px;
      color: rgba(255,255,255,0.65); font-size: 13px;
      text-decoration: none; cursor: pointer;
      transition: background 0.15s, color 0.15s; margin-bottom: 2px;
      width: 100%;
    }
    .nav-item:hover { background: rgba(255,255,255,0.08); color: #fff; }
    .nav-item.active { background: #185FA5; color: #fff; }
    .nav-group-btn { border: none; background: transparent; text-align: left; width: 100%; }
    .arrow { margin-left: auto; font-size: 10px; }
    .nav-group { margin-bottom: 2px; }
    .sub-menu { padding-left: 8px; margin-bottom: 4px; }
    .sub-group { margin-bottom: 4px; }
    .sub-item {
      display: flex; align-items: center; justify-content: space-between;
      gap: 8px;
      padding: 8px 10px 8px 28px; border-radius: 6px;
      color: rgba(255,255,255,0.65); font-size: 12px;
      text-decoration: none; transition: background 0.12s, color 0.12s;
      position: relative;
    }
    .sub-item::before {
      content: ''; width: 4px; height: 4px; border-radius: 50%;
      background: rgba(255,255,255,0.3); position: absolute; left: 14px;
    }
    .sub-item:hover { background: rgba(255,255,255,0.07); color: rgba(255,255,255,0.95); }
    .sub-item.active-sub { color: #7EB8F7; font-weight: 500; }
    .sub-item.active-sub::before { background: #7EB8F7; }
    .second-level { padding-left: 8px; margin-top: 2px; }
    .second-level-item { padding-left: 38px; font-size: 11px; }
    .nav-icon { font-size: 15px; flex-shrink: 0; }
    .sidebar-footer {
      border-top: 1px solid rgba(255,255,255,0.08);
      padding: 12px 14px;
    }
    .user-block { display: flex; align-items: center; gap: 10px; }
    .user-avatar {
      width: 32px; height: 32px; border-radius: 50%;
      background: #185FA5; display: flex; align-items: center;
      justify-content: center; font-size: 12px; font-weight: 600; color: #fff;
    }
    .user-info { flex: 1; min-width: 0; }
    .user-name { font-size: 12px; font-weight: 500; color: #fff; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .user-port { font-size: 10px; color: rgba(255,255,255,0.4); }
    .logout-btn {
      background: none; border: none; color: rgba(255,255,255,0.4);
      cursor: pointer; font-size: 16px; padding: 4px;
      transition: color 0.15s;
    }
    .logout-btn:hover { color: #e74c3c; }
  `]
})
export class SidebarComponent {
  openMenus = signal<Set<string>>(new Set());

  menuItems: MenuItem[] = [
    {
      label: 'Trafic marchandises', icon: '📦',
      children: [
        { label: 'Trafic général', route: '/marchandises/trafic-general' },
        {
          label: 'Trafic par produit',
          children: [
            { label: 'Hydrocarbures', route: '/marchandises/hydrocarbures' },
            { label: 'Autres liquides en vrac', route: '/marchandises/autres-liquides' },
            { label: 'Vrac solides alimentaires', route: '/marchandises/vrac-alimentaire' },
            { label: 'Vrac solides industriels', route: '/marchandises/vrac-industriel' },
            { label: 'Marchandises générales I', route: '/marchandises/generales-1' },
            { label: 'Marchandises générales II', route: '/marchandises/generales-2' },
            { label: 'Marchandises générales III', route: '/marchandises/generales-3' },
            { label: 'Marchandises unitisées', route: '/marchandises/unitisees' },
          ]
        },
        { label: 'Trafic par escale', route: '/marchandises/par-escale' },
        {
          label: 'Trafic par pays',
          children: [
            { label: 'Importations', route: '/marchandises/par-pays/import' },
            { label: 'Exportations', route: '/marchandises/par-pays/export' },
          ]
        },
        { label: 'Trafic par pavillon', route: '/marchandises/par-pavillon' },
        { label: 'Trafic par concessionnaire / entrepreneur', route: '/marchandises/par-concessionnaire' },
      ]
    },
    {
      label: 'Trafic conteneurs', icon: '🔲',
      children: [
        { label: 'Trafic général des conteneurs', route: '/conteneurs/general' },
        { label: 'Trafic par pays', route: '/conteneurs/par-pays' },
      ]
    },
    {
      label: 'Trafic UR', icon: '🚛',
      children: [
        { label: 'Trafic général des UR', route: '/ur/general' },
        { label: 'Trafic UR par pays', route: '/ur/par-pays' },
      ]
    },
    {
      label: 'Passagers & croisiéristes', icon: '👥',
      children: [
        { label: 'Saisie manuelle', route: '/passagers/saisie' },
        { label: 'Trafic passagers', route: '/passagers/trafic' },
      ]
    },
    {
      label: 'Indicateurs de rendement', icon: '📈',
      children: [
        { label: 'Attente en rade (h)', route: '/kpis/attente-rade' },
        { label: 'Escale moyenne (h)', route: '/kpis/escale-moyenne' },
        { label: 'Taux d’occupation par poste à quai (%)', route: '/kpis/taux-occupation' },
      ]
    },
  ];

  constructor(public authService: AuthService) {}

  menuKey(item: MenuItem, parent?: string) {
    return parent ? `${parent} > ${item.label}` : item.label;
  }

  toggle(label: string) {
    const s = new Set(this.openMenus());
    s.has(label) ? s.delete(label) : s.add(label);
    this.openMenus.set(s);
  }

  isOpen(label: string): boolean {
    return this.openMenus().has(label);
  }

  getUserInitiales(): string {
    const u = this.authService.currentUser();
    if (!u) return '--';
    return (u.nom[0] + (u.prenom?.[0] ?? '')).toUpperCase();
  }
}
