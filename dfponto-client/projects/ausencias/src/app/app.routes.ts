import { Routes } from '@angular/router';

export const ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'afastamentos' },
  {
    path: 'afastamentos',
    loadComponent: () =>
      import('./afastamentos/lista-afastamentos').then((m) => m.ListaAfastamentos),
  },
  {
    path: 'afastamentos/novo',
    loadComponent: () =>
      import('./afastamentos/formulario-afastamento').then((m) => m.FormularioAfastamento),
  },
  {
    path: 'afastamentos/:id',
    loadComponent: () =>
      import('./afastamentos/formulario-afastamento').then((m) => m.FormularioAfastamento),
  },
  {
    path: 'ferias',
    loadComponent: () => import('./ferias/lista-ferias').then((m) => m.ListaFerias),
  },
  {
    path: 'ferias/novo',
    loadComponent: () => import('./ferias/formulario-ferias').then((m) => m.FormularioFerias),
  },
  {
    path: 'ferias/:id',
    loadComponent: () => import('./ferias/formulario-ferias').then((m) => m.FormularioFerias),
  },
];
