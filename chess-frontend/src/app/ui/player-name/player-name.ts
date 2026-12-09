import { Component, inject, input } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { switchMap } from 'rxjs';
import { PlayerNames } from '../../use-cases/player-names';

@Component({
  selector: 'app-player-name',
  template: '{{ name() }}',
})
export class PlayerName {
  readonly playerId = input.required<string>();

  private readonly names = inject(PlayerNames);

  protected readonly name = toSignal(toObservable(this.playerId).pipe(switchMap((id) => this.names.nameOf(id))), {
    initialValue: '…',
  });
}
