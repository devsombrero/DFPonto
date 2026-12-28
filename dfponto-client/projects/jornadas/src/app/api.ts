import { Injectable } from '@angular/core';
import { RecursoApi } from '@dfponto/shared';
import { Escala, Jornada, Vinculo } from './modelos';

@Injectable({ providedIn: 'root' })
export class JornadaApi extends RecursoApi<Jornada> {
  constructor() {
    super('jornadas');
  }
}

@Injectable({ providedIn: 'root' })
export class EscalaApi extends RecursoApi<Escala> {
  constructor() {
    super('escalas');
  }
}

@Injectable({ providedIn: 'root' })
export class VinculoApi extends RecursoApi<Vinculo> {
  constructor() {
    super('vinculos');
  }
}
