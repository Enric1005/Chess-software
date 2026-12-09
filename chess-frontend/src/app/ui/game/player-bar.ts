import { Component, computed, input } from '@angular/core';
import { Color, Game, isTurnOf, remainingMillis } from '../../domain/game';
import { clockText } from '../time-texts';
import { colorName, playerName } from './game-texts';

@Component({
  selector: 'app-player-bar',
  templateUrl: './player-bar.html',
  styleUrl: './player-bar.css',
})
export class PlayerBar {
  readonly game = input.required<Game>();
  readonly color = input.required<Color>();
  readonly viewer = input.required<Color | null>();
  readonly millisSinceRead = input.required<number>();

  protected readonly name = computed(() => playerName(this.game(), this.color(), this.viewer()));
  protected readonly colorName = computed(() => colorName(this.color()));
  protected readonly hasTurn = computed(() => isTurnOf(this.game(), this.color()));
  protected readonly clock = computed(() => this.remainingTime());

  private remainingTime(): string {
    const millis = remainingMillis(this.game(), this.color(), this.millisSinceRead());
    return clockText(millis, this.game().clock.limitSeconds !== null);
  }
}
