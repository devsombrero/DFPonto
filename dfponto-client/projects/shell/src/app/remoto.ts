import { loadRemoteModule } from '@angular-architects/native-federation';
import { Routes } from '@angular/router';
import { RemotoIndisponivel } from './layout/remoto-indisponivel';

/** Carrega as rotas expostas pelo MFE; se ele estiver fora do ar, mostra um aviso. */
export function rotasDoRemoto(remoto: string, carregar = loadRemoteModule): () => Promise<Routes> {
  return () =>
    carregar(remoto, './routes')
      .then((m: { ROUTES: Routes }) => m.ROUTES)
      .catch(() => [{ path: '**', component: RemotoIndisponivel, data: { remoto } }]);
}
