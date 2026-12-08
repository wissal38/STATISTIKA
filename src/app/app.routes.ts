// ============================================================
// app.routes.ts — Routes principales STATISTIKA
// ============================================================
import { Routes } from '@angular/router';
import { authGuard, adminGuard, guestGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  // ── Auth (public) ──────────────────────────────────────────
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/login.component').then(m => m.LoginComponent)
  },

  // ── Dashboard ──────────────────────────────────────────────
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },

  // ── Import Excel ───────────────────────────────────────────
  {
    path: 'import',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/import/import.component').then(m => m.ImportComponent)
  },

  // ── Import File avec période ───────────────────────────────
  {
    path: 'import-file',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/import-file-page/import-file-page.component').then(m => m.ImportFilePageComponent)
  },

  // ── Marchandises ───────────────────────────────────────────
  { path: 'marchandises/trafic-general', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic général — catégories' } },
  { path: 'marchandises/hydrocarbures',   canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Hydrocarbures' } },
  { path: 'marchandises/par-pays',        canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par pays / continent' } },
  { path: 'marchandises/par-pavillon',    canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par pavillon' } },

  // ── Conteneurs ─────────────────────────────────────────────
  { path: 'conteneurs/general', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — trafic général' } },
  { path: 'conteneurs/par-pays', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par pays' } },

  // ── Unités roulantes ───────────────────────────────────────
  { path: 'ur/general', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — trafic général' } },
  { path: 'ur/par-pays', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — par pays' } },

  // ── Navires ────────────────────────────────────────────────


  // ── Passagers ──────────────────────────────────────────────
  {
    path: 'passagers/saisie',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/passagers/saisie-passagers.component').then(m => m.SaisiePassagersComponent)
  },
  { path: 'passagers/trafic', canActivate: [authGuard], loadComponent: () => import('./shared/components/page-placeholder.component').then(m => m.PagePlaceholderComponent), data: { titre: 'Trafic passagers', icone: '👥', endpoint: '/api/passagers/trafic' } },

  // ── KPIs ───────────────────────────────────────────────────
  { path: 'kpis/attente-rade', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Attente en rade (h)' } },
  { path: 'kpis/escale-moyenne', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Escale moyenne (h)' } },
  { path: 'kpis/taux-occupation', canActivate: [authGuard], loadComponent: () => import('./shared/components/import-page-wrapper/import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: "Taux d'occupation par quai" } },

  { path: '**', redirectTo: 'dashboard' }
];
