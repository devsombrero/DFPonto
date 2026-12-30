import { Routes } from '@angular/router';

export const ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'marcacoes' },
  {
    path: 'marcacoes',
    loadComponent: () => import('./marcacoes/lista-marcacoes').then((m) => m.ListaMarcacoes),
  },
  {
    path: 'apuracoes',
    loadComponent: () => import('./apuracoes/lista-apuracoes').then((m) => m.ListaApuracoes),
  },
  {
    path: 'banco-horas',
    loadComponent: () => import('./banco-horas/extrato-banco').then((m) => m.ExtratoBanco),
  },
];
