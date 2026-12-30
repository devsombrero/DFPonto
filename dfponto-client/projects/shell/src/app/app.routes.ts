import { Routes } from '@angular/router';
import { Inicio } from './inicio/inicio';
import { DOMINIOS } from './navegacao';
import { rotasDoRemoto } from './remoto';

export const routes: Routes = [
  { path: '', component: Inicio, title: 'DFPonto' },
  ...DOMINIOS.map((dominio) => ({
    path: dominio.remoto,
    title: `${dominio.nome} | DFPonto`,
    loadChildren: rotasDoRemoto(dominio.remoto),
  })),
  { path: '**', redirectTo: '' },
];
