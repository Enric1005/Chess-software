import { Component, computed, input, output } from '@angular/core';
import { Color, Game, isTurnOf, opponentOf, remainingMillis } from '../../domain/game';

export type GameButtonAction = 'resign' | 'closeRoom' | 'claimTimeout';

interface GameButton {
  readonly action: GameButtonAction;
  readonly label: string;
  readonly isVisible: (game: Game, player: Color, millisSinceRead: number) => boolean;
}

const gameButtons: readonly GameButton[] = [
  { action: 'resign', label: 'Rendirse', isVisible: canResign },
  { action: 'closeRoom', label: 'Cerrar sala', isVisible: canCloseRoom },
  { action: 'claimTimeout', label: 'Reclamar victoria por tiempo', isVisible: canClaimTimeout },
];

@Component({
  selector: 'app-game-buttons',
  templateUrl: './game-buttons.html',
  styleUrl: './game-buttons.css',
})
export class GameButtons {
  readonly game = input.required<Game>();
  readonly player = input.required<Color>();
  readonly millisSinceRead = input.required<number>();
  readonly pressed = output<GameButtonAction>();

  protected readonly visibleButtons = computed(() =>
    gameButtons.filter((button) => button.isVisible(this.game(), this.player(), this.millisSinceRead())),
  );
}

function canResign(game: Game): boolean {
  return game.status === 'IN_PROGRESS';
}

function canCloseRoom(game: Game, player: Color): boolean {
  return game.status === 'WAITING' && player === 'white';
}

function canClaimTimeout(game: Game, player: Color, millisSinceRead: number): boolean {
  const rival = opponentOf(player);
  if (!isTurnOf(game, rival) || game.clock.limitSeconds === null) return false;
  return remainingMillis(game, rival, millisSinceRead) === 0;
}
