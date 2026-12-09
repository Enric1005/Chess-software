import { Component, computed, input } from '@angular/core';
import { Color, Game, isTurnOf, remainingMillis } from '../../domain/game';
import { PlayerName } from '../player-name/player-name';
import { clockText } from '../time-texts';
import { colorName } from './game-texts';

@Component({
  selector: 'app-player-bar',
  imports: [PlayerName],
  templateUrl: './player-bar.html',
  styleUrl: './player-bar.css',
})
export class PlayerBar {
  readonly game = input.required<Game>();
  readonly color = input.required<Color>();
  readonly viewer = input.required<Color | null>();
  readonly millisSinceRead = input.required<number>();

  protected readonly playerId = computed(() => (this.color() === 'white' ? this.game().whitePlayerId : this.game().blackPlayerId));
  protected readonly sideText = computed(() => this.sideOf(this.color()));
  protected readonly hasTurn = computed(() => isTurnOf(this.game(), this.color()));
  protected readonly clock = computed(() => this.remainingTime());

  private sideOf(color: Color): string {
    return this.viewer() === color ? `tú, ${colorName(color)}` : colorName(color);
  }

  private remainingTime(): string {
    const millis = remainingMillis(this.game(), this.color(), this.millisSinceRead());
    return clockText(millis, this.game().clock.limitSeconds !== null);
  }
}
