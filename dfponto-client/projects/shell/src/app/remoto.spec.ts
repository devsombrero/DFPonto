import { Routes } from '@angular/router';
import { RemotoIndisponivel } from './layout/remoto-indisponivel';
import { rotasDoRemoto } from './remoto';

describe('rotasDoRemoto', () => {
  it('usa as rotas expostas pelo MFE', async () => {
    const rotas: Routes = [{ path: 'empresas' }];
    const carregar = vi.fn().mockResolvedValue({ ROUTES: rotas });

    await expect(rotasDoRemoto('cadastros', carregar)()).resolves.toBe(rotas);
    expect(carregar).toHaveBeenCalledWith('cadastros', './routes');
  });

  it('mostra o aviso quando o MFE está fora do ar', async () => {
    const carregar = vi.fn().mockRejectedValue(new Error('offline'));

    const rotas = await rotasDoRemoto('ponto', carregar)();

    expect(rotas).toEqual([
      { path: '**', component: RemotoIndisponivel, data: { remoto: 'ponto' } },
    ]);
  });
});
