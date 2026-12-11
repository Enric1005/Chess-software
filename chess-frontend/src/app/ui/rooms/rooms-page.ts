import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable, Subject } from 'rxjs';
import { Game, TimeControl, limitSecondsOf, maxRoomNameLength, timeControls } from '../../domain/game';
import { canPlay } from '../../domain/session';
import { CurrentSession } from '../../session/current-session';
import { CreateRoom } from '../../use-cases/create-room';
import { GameActions } from '../../use-cases/game-actions';
import { PlayerName } from '../player-name/player-name';
import { ListGames, noGamesYet } from '../../use-cases/list-games';
import { timeLimitText } from '../time-texts';

@Component({
  selector: 'app-rooms-page',
  imports: [FormsModule, PlayerName],
  templateUrl: './rooms-page.html',
  styleUrl: './rooms-page.css',
})
export class RoomsPage {
  private readonly listGames = inject(ListGames);
  private readonly createRoom = inject(CreateRoom);
  private readonly actions = inject(GameActions);
  private readonly router = inject(Router);
  private readonly current = inject(CurrentSession);
  private readonly refreshes = new Subject<void>();

  protected readonly timeControls = timeControls;
  protected readonly limitSecondsOf = limitSecondsOf;
  protected readonly timeLimitText = timeLimitText;
  protected readonly maxRoomNameLength = maxRoomNameLength;
  protected readonly timeControl = signal<TimeControl>('10');
  protected readonly roomName = signal('');
  protected readonly isPrivate = signal(false);
  protected readonly code = signal('');
  protected readonly canPlay = computed(() => this.sessionCanPlay());
  protected readonly openRooms = toSignal(this.listGames.watch('WAITING', this.refreshes), { initialValue: noGamesYet });
  protected readonly gamesInProgress = toSignal(this.listGames.watch('IN_PROGRESS', this.refreshes), { initialValue: noGamesYet });
  protected readonly failure = signal<string | null>(null);

  protected create(): void {
    const room = { name: this.roomName(), isPrivate: this.isPrivate() };
    this.enter(this.createRoom.execute(this.current.playerId(), this.timeControl(), room));
  }

  protected join(room: Game): void {
    this.enter(this.actions.join(room.id, this.current.playerId()));
  }

  protected joinByCode(): void {
    this.enter(this.actions.joinByCode(this.code(), this.current.playerId()));
  }

  protected open(game: Game): void {
    this.router.navigate(['/games', game.id]);
  }

  protected isMine(game: Game): boolean {
    const playerId = this.current.playerId();
    return game.whitePlayerId === playerId || game.blackPlayerId === playerId;
  }

  private sessionCanPlay(): boolean {
    const session = this.current.session();
    return session !== null && canPlay(session);
  }

  private enter(request: Observable<Game>): void {
    request.subscribe({
      next: (game) => this.open(game),
      error: (error: Error) => this.roomFailed(error),
    });
  }

  private roomFailed(error: Error): void {
    this.failure.set(error.message);
    this.refreshes.next();
  }
}
