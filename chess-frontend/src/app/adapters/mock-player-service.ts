import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { Player } from '../domain/player';
import { PlayerService } from '../ports/player-service';

const guestPrefix = 'invitado_';

@Injectable()
export class MockPlayerService implements PlayerService {
  player(playerId: string): Observable<Player> {
    return of({ id: playerId, username: playerId, guest: playerId.startsWith(guestPrefix) });
  }
}
