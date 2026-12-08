import { TestBed } from '@angular/core/testing';
import { Color, Game } from '../../domain/game';
import { gameWith } from '../../testing/games';
import { PlayerBar } from './player-bar';

describe('PlayerBar', () => {
  async function barOf(game: Game, color: Color): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(PlayerBar);
    fixture.componentRef.setInput('game', game);
    fixture.componentRef.setInput('color', color);
    fixture.componentRef.setInput('millisSinceRead', 2_000);
    await fixture.whenStable();
    return fixture.nativeElement.querySelector('.player');
  }

  it('marks the player to move and runs their clock', async () => {
    const bar = await barOf(gameWith({}), 'white');

    expect(bar.textContent).toContain('ana (blancas)');
    expect(bar.textContent).toContain('4:58');
    expect(bar.classList).toContain('turn');
  });

  it('leaves the clock of the other player still', async () => {
    const bar = await barOf(gameWith({}), 'black');

    expect(bar.textContent).toContain('5:00');
    expect(bar.classList).not.toContain('turn');
  });

  it('says when the rival has not arrived', async () => {
    const bar = await barOf(gameWith({ status: 'WAITING', blackPlayerId: null }), 'black');

    expect(bar.textContent).toContain('Esperando rival (negras)');
  });
});
