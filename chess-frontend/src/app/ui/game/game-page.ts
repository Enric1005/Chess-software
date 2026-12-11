import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable, Subject, interval, map, switchMap } from 'rxjs';
import { needsPromotion } from '../../domain/board';
import { Color, Game, Move, PromotionPiece, colorOf, isPrivateRoomOf, opponentOf } from '../../domain/game';
import { CurrentSession } from '../../session/current-session';
import { GameActions } from '../../use-cases/game-actions';
import { WatchGame, noGameYet } from '../../use-cases/watch-game';
import { ChessBoard, MoveRequest } from '../board/chess-board';
import { GameButtonAction, GameButtons } from './game-buttons';
import { statusText } from './game-texts';
import { PlayerBar } from './player-bar';
import { PromotionPicker } from './promotion-picker';

const clockTickMillis = 250;

@Component({
  selector: 'app-game-page',
  imports: [RouterLink, ChessBoard, GameButtons, PlayerBar, PromotionPicker],
  templateUrl: './game-page.html',
  styleUrl: './game-page.css',
})
export class GamePage {
  readonly id = input.required<string>();

  private readonly watchGame = inject(WatchGame);
  private readonly actions = inject(GameActions);
  private readonly playerId = inject(CurrentSession).playerId;
  private readonly refreshes = new Subject<void>();
  private readonly update = toSignal(
    toObservable(this.id).pipe(switchMap((id) => this.watchGame.watch(id, this.refreshes))),
    { initialValue: noGameYet },
  );
  private readonly now = toSignal(interval(clockTickMillis).pipe(map(() => Date.now())), { initialValue: Date.now() });

  protected readonly game = computed(() => this.update().game);
  protected readonly loadFailure = computed(() => this.update().failure);
  protected readonly millisSinceRead = computed(() => this.now() - this.update().readAt);
  protected readonly actionFailure = signal<string | null>(null);
  protected readonly pendingPromotion = signal<MoveRequest | null>(null);
  protected readonly myColor = computed(() => this.colorInGame());
  protected readonly orientation = computed<Color>(() => this.myColor() ?? 'white');
  protected readonly rivalColor = computed(() => opponentOf(this.orientation()));
  protected readonly lastMove = computed(() => this.game()?.moves.at(-1) ?? null);

  protected isMyPrivateRoom(game: Game): boolean {
    return isPrivateRoomOf(game, this.playerId());
  }

  protected status(game: Game): string {
    return statusText(game, this.myColor());
  }

  protected requestMove(game: Game, request: MoveRequest): void {
    if (needsPromotion(game.fen, request.from, request.to)) return this.pendingPromotion.set(request);
    this.play(request);
  }

  protected promote(request: MoveRequest, promotion: PromotionPiece): void {
    this.pendingPromotion.set(null);
    this.play({ ...request, promotion });
  }

  protected press(action: GameButtonAction): void {
    this.send(this.actions[action](this.id(), this.playerId()));
  }

  private play(move: Move): void {
    this.send(this.actions.move(this.id(), this.playerId(), move));
  }

  private send(request: Observable<Game>): void {
    request.subscribe({
      next: () => this.actionDone(),
      error: (error: Error) => this.actionFailure.set(error.message),
    });
  }

  private actionDone(): void {
    this.actionFailure.set(null);
    this.refreshes.next();
  }

  private colorInGame(): Color | null {
    const game = this.game();
    if (game === null) return null;
    return colorOf(game, this.playerId());
  }
}
