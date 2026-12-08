import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [CommonModule],
  template: `
    <header class="topbar">
      <div class="topbar-title">{{ titre }}</div>
      <button class="btn-logout" type="button" (click)="logout()">Déconnexion</button>
    </header>
  `,
  styles: [
    `
      .topbar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        min-height: 56px;
        padding: 0 18px;
        background: #ffffff;
        border-bottom: 1px solid #e5e7eb;
      }
      .topbar-title {
        font-size: 1rem;
        font-weight: 600;
        color: #1f2937;
      }

      .btn-logout {
        padding: 8px 14px;
        border-radius: 12px;
        border: 1px solid #e5e7eb;
        background: #f8fafc;
        color: #1f2937;
        font-weight: 600;
        cursor: pointer;
        transition: background 0.2s, color 0.2s;
      }

      .btn-logout:hover {
        background: #eff6ff;
      }
    `
  ]
})
export class TopbarComponent {
  @Input() titre = 'Statistika';

  constructor(private router: Router) {}

  logout(): void {
    localStorage.removeItem('stat_access_token');
    localStorage.removeItem('stat_refresh_token');
    localStorage.removeItem('stat_user');
    this.router.navigate(['/login']);
  }
}
