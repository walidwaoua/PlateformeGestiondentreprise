import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';

import { authConfig } from './auth.config';
import { AuthService } from './auth.service';

export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const isTrusted = authConfig.trustedApiBaseUrls.some(baseUrl => req.url.startsWith(baseUrl));

  if (!isTrusted || !auth.isAuthenticated()) {
    return next(req);
  }

  return from(auth.ensureActiveToken()).pipe(
    switchMap(token => {
      if (!token) {
        return next(req);
      }
      return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
    }),
  );
};
