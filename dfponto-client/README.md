# DFPonto Client

Interface web do DFPonto em Angular com Angular Material, dividida em microfrontends com Native Federation. Todas as chamadas vão para o gateway (`/api/v1/...`).

## Projetos

| Projeto | Porta | Conteúdo |
|---|---:|---|
| `shell` | 4200 | Layout, menu e carregamento dos MFEs pelo `federation.manifest.json` |
| `cadastros` | 4201 | Empresas, cargos, departamentos, colaboradores e vínculos |
| `jornadas` | 4202 | Jornadas e escalas |
| `ponto` | 4203 | Marcações, apuração diária e banco de horas |
| `ausencias` | 4204 | Afastamentos e férias |
| `shared` | - | Cliente REST, paginação, mensagens de erro e componentes comuns (`@dfponto/shared`) |

Se um MFE não estiver no ar, o shell mostra um aviso na rota dele e o resto continua funcionando.

## Como executar

Com o gateway e os serviços no ar (veja o README da raiz):

```bash
npm install
npx ng serve shell
npx ng serve cadastros   # e os outros MFEs que quiser usar
```

O `ng serve` encaminha `/api` para `http://localhost:8080` pelo `proxy.conf.json`. O gateway libera CORS para `http://localhost:4200`; para outra origem, defina `CLIENT_ORIGINS` no gateway.

## Verificações

```bash
npx ng lint
npx ng test shell --watch=false
npx ng build shell
```
