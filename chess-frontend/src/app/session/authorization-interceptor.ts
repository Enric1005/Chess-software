import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { CurrentSession } from './current-session';
import { signInPath } from './require-session';

const unauthorizedStatus = 401;

export function bearer(token: string): string {
  return `Bearer ${token}`;
}

export const authorization: HttpInterceptorFn = (request, next) => {
  const current = inject(CurrentSession);
  const router = inject(Router);
  const token = current.session()?.token ?? null;
  if (token === null || request.headers.has('Authorization')) return next(request);
  return next(request.clone({ setHeaders: { Authorization: bearer(token) } })).pipe(
    catchError((error: unknown) => signInAgainAfter(error, current, router)),
  );
};

function signInAgainAfter(error: unknown, current: CurrentSession, router: Router): Observable<never> {
  if (error instanceof HttpErrorResponse && error.status === unauthorizedStatus) {
    current.end();
    router.navigateByUrl(signInPath);
  }
  return throwError(() => error);
}
