import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

import { SessionService } from '../session/session.service';

/**
 * Keeps administrator screens out of the customer UI. This is a usability guard only —
 * the backend independently enforces every admin permission, so bypassing it in the
 * browser gains nothing.
 */
export const adminGuard: CanActivateFn = () => {
  const sessionService = inject(SessionService);
  const router = inject(Router);

  if (!sessionService.isLoggedIn()) {
    router.navigate(['/login']);

    return false;
  }

  if (sessionService.isAdmin()) {
    return true;
  }

  router.navigate(['/dashboard']);

  return false;
};
