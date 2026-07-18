import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { SessionService } from '../session/session.service';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.url.includes('/api/auth/login') || request.url.includes('/api/auth/register')) {
    return next(request);
  }

  const sessionService = inject(SessionService);

  const token = sessionService.getToken();

  if (token) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
  }

  return next(request);
};
