import { Observable, exhaustMap, startWith, switchMap, timer } from 'rxjs';

export function poll<T>(load: () => Observable<T>, everyMillis: number, refreshes: Observable<void>): Observable<T> {
  return refreshes.pipe(
    startWith(undefined),
    switchMap(() => timer(0, everyMillis).pipe(exhaustMap(load))),
  );
}
