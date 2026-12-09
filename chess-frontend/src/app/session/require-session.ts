import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { CurrentSession } from './current-session';

export const signInPath = '/sign-in';

export const requireSession: CanActivateFn = () => {
  if (inject(CurrentSession).session() !== null) return true;
  return inject(Router).createUrlTree([signInPath]);
};
