import { Component } from '@angular/core';
import { CommonModule, NgIf } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { SidebarComponent } from './layout/sidebar/sidebar.component';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, NgIf, RouterOutlet, SidebarComponent],
  template: `
    <div *ngIf="auth.isLoggedIn(); else loginPage" class="app-shell">
      <app-sidebar></app-sidebar>
      <main class="app-main">
        <router-outlet></router-outlet>
      </main>
    </div>

    <ng-template #loginPage>
      <router-outlet></router-outlet>
    </ng-template>
  `,
  styles: [`
    .app-shell { display: flex; height: 100vh; overflow: hidden; }
    .app-main { flex: 1; overflow: hidden; display: flex; flex-direction: column; }
  `]
})
export class AppComponent {
  constructor(public auth: AuthService) {}
}