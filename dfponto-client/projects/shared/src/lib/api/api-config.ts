import { InjectionToken } from '@angular/core';

/** Endereço do gateway. Vazio usa a mesma origem, com o proxy do `ng serve`. */
export const API_URL = new InjectionToken<string>('API_URL', { factory: () => '' });
