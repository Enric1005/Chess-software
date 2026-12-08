import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Observable, Subject } from 'rxjs';
import { Game, TimeControl, limitSecondsOf, timeControls } from '../../domain/game';
import { PlayerIdentity } from '../../session/player-identity';
import { CreateRoom } from '../../use-cases/create-room';
import { GameActions } from '../../use-cases/game-actions';
import { ListOpenRooms, noRoomsYet } from '../../use-cases/list-open-rooms';
import { timeLimitText } from '../time-texts';

@Component({
  selector: 'app-rooms-page',
  imports: [FormsModule],
  templateUrl: './rooms-page.html',
  styleUrl: './rooms-page.css',
})
export class RoomsPage {
  private readonly listOpenRooms = inject(ListOpenRooms);
  private readonly createRoom = inject(CreateRoom);
  private readonly actions = inject(GameActions);
  private readonly router = inject(Router);
  private readonly refreshes = new Subject<void>();

  protected readonly identity = inject(PlayerIdentity);
  protected readonly timeControls = timeControls;
  protected readonly limitSecondsOf = limitSecondsOf;
  protected readonly timeLimitText = timeLimitText;
  protected readonly timeControl = signal<TimeControl>('10');
  protected readonly openRooms = toSignal(this.listOpenRooms.watch(this.refreshes), { initialValue: noRoomsYet });
  protected readonly failure = signal<string | null>(null);

  protected create(): void {
    this.enter(this.createRoom.execute(this.identity.playerId(), this.timeControl()));
  }

  protected join(room: Game): void {
    this.enter(this.actions.join(room.id, this.identity.playerId()));
  }

  protected open(room: Game): void {
    this.router.navigate(['/games', room.id]);
  }

  protected isMine(room: Game): boolean {
    return room.whitePlayerId === this.identity.playerId().trim();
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
