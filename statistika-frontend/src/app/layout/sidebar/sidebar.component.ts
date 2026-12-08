import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <aside class="sidebar">
      <div class="sidebar-brand">STATISTIKA</div>
      <nav class="sidebar-nav">
        <a routerLink="/dashboard" class="nav-link">Tableau de bord</a>
      </nav>
    </aside>
  `,
  styles: [
    `
      .sidebar {
        width: 240px;
        min-width: 240px;
        background: #111827;
        color: #f8fafc;
        display: flex;
        flex-direction: column;
        gap: 16px;
        padding: 20px 16px;
      }
      .sidebar-brand {
        font-size: 1rem;
        font-weight: 700;
        letter-spacing: 0.12em;
      }
      .sidebar-nav {
        display: flex;
        flex-direction: column;
        gap: 10px;
      }
      .nav-link {
        color: #e5e7eb;
        text-decoration: none;
        padding: 10px 12px;
        border-radius: 10px;
      }
      .nav-link:hover {
        background: rgba(255,255,255,0.08);
      }
    `
  ]
})
export class SidebarComponent {}
