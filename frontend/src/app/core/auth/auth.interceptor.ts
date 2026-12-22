import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';

import { authConfig } from './auth.config';
import { AuthService } from './auth.service';

export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const isTrusted = authConfig.trustedApiBaseUrls.some(baseUrl => isTrustedApiUrl(req.url, baseUrl));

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

function isTrustedApiUrl(requestUrl: string, baseUrl: string): boolean {
  try {
    const request = new URL(requestUrl, window.location.origin);
    const base = new URL(baseUrl, window.location.origin);
    const basePath = base.pathname.replace(/\/$/, '');
    return request.origin === base.origin
      && (request.pathname === basePath || request.pathname.startsWith(basePath + '/'));
  } catch {
    return false;
  }
}
