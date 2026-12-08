import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () => import('./auth/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'import',
    loadComponent: () => import('./import.component').then(m => m.ImportComponent)
  },
  {
    path: 'import-manifeste',
    loadComponent: () => import('./manifeste-import.component').then(m => m.ManifesteImportComponent)
  },
  {
    path: 'indicateurs',
    loadComponent: () => import('./indicateurs/indicateurs.component').then(m => m.IndicateursComponent)
  },
  {
    path: 'performance',
    loadComponent: () => import('./performance/performance.component').then(m => m.PerformanceComponent)
  },
  {
    path: 'ur-navires',
    loadComponent: () => import('./ur-navires/ur-navires.component').then(m => m.UrNaviresComponent)
  },
  {
    path: 'analyse-escale',
    loadComponent: () => import('./analyse-escale/analyse-escale.component').then(m => m.AnalyseEscaleComponent)
  },

  // Trafic marchandises
  { path: 'marchandises/trafic-general', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic général', } },
  { path: 'marchandises/hydrocarbures', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Hydrocarbures', } },
  { path: 'marchandises/autres-liquides', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Autres liquides en vrac', } },
  { path: 'marchandises/vrac-alimentaire', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Vrac solides alimentaires', } },
  { path: 'marchandises/vrac-industriel', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Vrac solides industriels', } },
  { path: 'marchandises/generales-1', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Marchandises générales I', } },
  { path: 'marchandises/generales-2', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Marchandises générales II', } },
  { path: 'marchandises/generales-3', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Marchandises générales III', } },
  { path: 'marchandises/unitisees', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Marchandises unitisées', } },
  { path: 'marchandises/par-escale', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par escale', } },
  { path: 'marchandises/par-pays/import', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par pays — importations', } },
  { path: 'marchandises/par-pays/export', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par pays — exportations', } },
  { path: 'marchandises/par-pavillon', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par pavillon', } },
  { path: 'marchandises/par-concessionnaire', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic par concessionnaire / entrepreneur', } },

  // Trafic conteneurs
  { path: 'conteneurs/general', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic général des conteneurs', } },
  { path: 'conteneurs/par-navire', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par type de navire', } },
  { path: 'conteneurs/par-escale', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par escale', } },
  { path: 'conteneurs/par-pays', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par pays', } },
  { path: 'conteneurs/par-armateur', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par armateur / consignataire', } },
  { path: 'conteneurs/par-concessionnaire', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Conteneurs — par concessionnaire', } },

  // Trafic UR
  { path: 'ur/general', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic général des UR', } },
  { path: 'ur/par-navire', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — par type de navire', } },
  { path: 'ur/par-escale', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — par escale', } },
  { path: 'ur/par-pays', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — par pays', } },
  { path: 'ur/par-armateur', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'UR — par armateur / consignataire', } },
  { path: 'ur/voitures-concess', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Voitures par concessionnaire', } },
  { path: 'ur/voitures-armateur', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Voitures par armateur', } },

  // Trafic navires
  { path: 'navires/par-type', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Navires — par type', } },
  { path: 'navires/par-tjb', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Navires — par tranche TJB', } },
  { path: 'navires/par-volume', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Navires — par tranche de volume', } },
  { path: 'navires/par-armateur', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Navires — par armateur / consignataire', } },

  // Passagers
  { path: 'passagers/saisie', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Saisie manuelle — Passagers', } },
  { path: 'passagers/trafic', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic passagers', } },
  { path: 'passagers/croisiere', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Trafic croisiéristes', } },

  // KPIs
  { path: 'kpis/attente-rade', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Attente en rade (h)', } },
  { path: 'kpis/escale-moyenne', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Escale moyenne (h)', } },
  { path: 'kpis/taux-occupation', loadComponent: () => import('./import-page-wrapper.component').then(m => m.ImportPageWrapperComponent), data: { titre: 'Taux d’occupation par poste à quai (%)', } },
  { path: 'kpis/analyze', loadComponent: () => import('./kpi-dashboard.component').then(m => m.KpiDashboardComponent), data: { titre: 'Analyse KPI fichier', } },

  { path: '**', redirectTo: 'login' }
];
