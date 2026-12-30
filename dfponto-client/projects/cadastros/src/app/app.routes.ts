import { Routes } from '@angular/router';

export const ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'empresas' },
  {
    path: 'empresas',
    title: 'Empresas | DFPonto',
    children: [
      {
        path: '',
        loadComponent: () => import('./empresas/lista-empresas').then((m) => m.ListaEmpresas),
      },
      {
        path: 'novo',
        loadComponent: () =>
          import('./empresas/formulario-empresa').then((m) => m.FormularioEmpresa),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./empresas/formulario-empresa').then((m) => m.FormularioEmpresa),
      },
    ],
  },
  {
    path: 'cargos',
    title: 'Cargos | DFPonto',
    children: [
      { path: '', loadComponent: () => import('./cargos/lista-cargos').then((m) => m.ListaCargos) },
      {
        path: 'novo',
        loadComponent: () => import('./cargos/formulario-cargo').then((m) => m.FormularioCargo),
      },
      {
        path: ':id',
        loadComponent: () => import('./cargos/formulario-cargo').then((m) => m.FormularioCargo),
      },
    ],
  },
  {
    path: 'departamentos',
    title: 'Departamentos | DFPonto',
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./departamentos/lista-departamentos').then((m) => m.ListaDepartamentos),
      },
      {
        path: 'novo',
        loadComponent: () =>
          import('./departamentos/formulario-departamento').then((m) => m.FormularioDepartamento),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./departamentos/formulario-departamento').then((m) => m.FormularioDepartamento),
      },
    ],
  },
  {
    path: 'colaboradores',
    title: 'Colaboradores | DFPonto',
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./colaboradores/lista-colaboradores').then((m) => m.ListaColaboradores),
      },
      {
        path: 'novo',
        loadComponent: () =>
          import('./colaboradores/cadastro-colaborador').then((m) => m.CadastroColaborador),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./colaboradores/edicao-colaborador').then((m) => m.EdicaoColaborador),
      },
    ],
  },
  {
    path: 'vinculos',
    title: 'Vínculos | DFPonto',
    children: [
      {
        path: '',
        loadComponent: () => import('./vinculos/lista-vinculos').then((m) => m.ListaVinculos),
      },
      {
        path: 'novo',
        loadComponent: () =>
          import('./vinculos/formulario-vinculo').then((m) => m.FormularioVinculo),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./vinculos/formulario-vinculo').then((m) => m.FormularioVinculo),
      },
    ],
  },
];
