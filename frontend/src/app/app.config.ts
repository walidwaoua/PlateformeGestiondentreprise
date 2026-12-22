import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { APP_INITIALIZER, ApplicationConfig, inject, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, Router, withInMemoryScrolling, withViewTransitions } from '@angular/router';

import { AuthService } from './core/auth/auth.service';
import { authTokenInterceptor } from './core/auth/auth.interceptor';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([authTokenInterceptor])),
    provideRouter(
      routes,
      withInMemoryScrolling({ anchorScrolling: 'enabled' }),
      withViewTransitions({
        skipInitialTransition: true,
        onViewTransitionCreated: ({ transition }) => {
          const router = inject(Router);
          const destination = router.currentNavigation()?.finalUrl;
          if (window.matchMedia('(prefers-reduced-motion: reduce)').matches
            || (destination && router.isActive(destination, {
              paths: 'exact', queryParams: 'ignored', fragment: 'ignored', matrixParams: 'ignored',
            }))) {
            transition.skipTransition();
          }
        },
      }),
    ),
    {
      provide: APP_INITIALIZER,
      multi: true,
      deps: [AuthService],
      useFactory: (auth: AuthService) => () => auth.initialize(),
    },
  ]
};
