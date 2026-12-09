import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, shareReplay } from 'rxjs';
import { displayName, unknownPlayerName } from '../domain/player';
import { playerService } from '../ports/player-service';

@Injectable({ providedIn: 'root' })
export class PlayerNames {
  private readonly service = inject(playerService);
  private readonly names = new Map<string, Observable<string>>();

  nameOf(playerId: string): Observable<string> {
    const known = this.names.get(playerId);
    if (known) return known;
    const name = this.load(playerId);
    this.names.set(playerId, name);
    return name;
  }

  private load(playerId: string): Observable<string> {
    return this.service.player(playerId).pipe(
      map(displayName),
      catchError(() => this.forget(playerId)),
      shareReplay(1),
    );
  }

  private forget(playerId: string): Observable<string> {
    this.names.delete(playerId);
    return of(unknownPlayerName);
  }
}
