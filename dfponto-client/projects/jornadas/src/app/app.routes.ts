import { Routes } from '@angular/router';

export const ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'jornadas' },
  {
    path: 'jornadas',
    children: [
      {
        path: '',
        loadComponent: () => import('./jornadas/lista-jornadas').then((m) => m.ListaJornadas),
      },
      {
        path: 'novo',
        loadComponent: () =>
          import('./jornadas/formulario-jornada').then((m) => m.FormularioJornada),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./jornadas/formulario-jornada').then((m) => m.FormularioJornada),
      },
    ],
  },
  {
    path: 'escalas',
    children: [
      {
        path: '',
        loadComponent: () => import('./escalas/lista-escalas').then((m) => m.ListaEscalas),
      },
      {
        path: 'novo',
        loadComponent: () => import('./escalas/formulario-escala').then((m) => m.FormularioEscala),
      },
      {
        path: ':id',
        loadComponent: () => import('./escalas/formulario-escala').then((m) => m.FormularioEscala),
      },
    ],
  },
];
