import {
  withNativeFederation,
  fromPackageJson,
  mappingsFromWorkspace,
} from '@angular-architects/native-federation/config';

export default withNativeFederation({
  name: 'ausencias',

  exposes: {
    './routes': './projects/ausencias/src/app/app.routes.ts',
  },

  //shareScope: autoShareScope({level: 'minor'}),

  shared: fromPackageJson()
    .patch(['@angular/*'], { includeSecondaries: { keepAll: true } })
    .override({
      '@angular/common/locales/pt': {
        singleton: true,
        strictVersion: true,
        requiredVersion: 'auto',
      },
    }),

  sharedMappings: mappingsFromWorkspace({ singleton: true }).filter(['@dfponto/*']).get(),

  skip: ['rxjs/ajax', 'rxjs/fetch', 'rxjs/testing', 'rxjs/webSocket', /\/schematics/, /\/testing/],

  // Please read our docs about configuring native federation:
  // https://native-federation.com/docs/v4/angular-adapter/configuration/

  features: {
    denseChunking: true,
    denseExternals: true,
    strictImports: false,
  },
});
