import { Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { Color, Move } from '../../domain/game';
import { Match, colorIn, positionsOf } from '../../domain/match';
import { CurrentSession } from '../../session/current-session';
import { ReplayMatch } from '../../use-cases/replay-match';
import { ChessBoard } from '../board/chess-board';
import { PlayerName } from '../player-name/player-name';
import { positionText, resultText } from './match-texts';

@Component({
  selector: 'app-match-page',
  imports: [RouterLink, ChessBoard, PlayerName],
  templateUrl: './match-page.html',
  styleUrl: './match-page.css',
})
export class MatchPage {
  readonly id = input.required<string>();

  private readonly replayMatch = inject(ReplayMatch);
  private readonly playerId = inject(CurrentSession).playerId;
  private readonly replay = toSignal(toObservable(this.id).pipe(switchMap((id) => this.replayMatch.load(id))), {
    initialValue: null,
  });

  protected readonly match = computed(() => this.replay()?.match ?? null);
  protected readonly failure = computed(() => this.replay()?.failure ?? null);
  protected readonly positions = computed(() => this.positionsOfMatch());
  protected readonly lastIndex = computed(() => this.positions().length - 1);
  protected readonly index = signal(0);
  protected readonly viewer = computed(() => this.viewerColor());
  protected readonly orientation = computed<Color>(() => this.viewer() ?? 'white');
  protected readonly lastMove = computed(() => this.moveBefore(this.index()));

  protected result(match: Match): string {
    return resultText(match, this.viewer());
  }

  protected position(match: Match): string {
    return positionText(match.moves, this.index());
  }

  protected goTo(index: number): void {
    this.index.set(Math.min(Math.max(index, 0), this.lastIndex()));
  }

  private positionsOfMatch(): string[] {
    const match = this.match();
    return match === null ? [] : positionsOf(match);
  }

  private viewerColor(): Color | null {
    const match = this.match();
    return match === null ? null : colorIn(match, this.playerId());
  }

  private moveBefore(index: number): Move | null {
    const move = this.match()?.moves[index - 1];
    return move ? { from: move.from, to: move.to } : null;
  }
}
