import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Color, Game } from '../../domain/game';
import { gameWith } from '../../testing/games';
import { GameButtonAction, GameButtons } from './game-buttons';

describe('GameButtons', () => {
  async function buttonsFor(game: Game, player: Color, millisSinceRead = 0): Promise<ComponentFixture<GameButtons>> {
    const fixture = TestBed.createComponent(GameButtons);
    fixture.componentRef.setInput('game', game);
    fixture.componentRef.setInput('player', player);
    fixture.componentRef.setInput('millisSinceRead', millisSinceRead);
    await fixture.whenStable();
    return fixture;
  }

  function labelsOf(fixture: ComponentFixture<GameButtons>): (string | null)[] {
    const buttons: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('button'));
    return buttons.map((button) => button.textContent);
  }

  it('lets a player resign while the game is being played', async () => {
    expect(labelsOf(await buttonsFor(gameWith({}), 'white'))).toEqual(['Rendirse']);
  });

  it('lets only the creator close a room without a rival', async () => {
    const room = gameWith({ status: 'WAITING', blackPlayerId: null });

    expect(labelsOf(await buttonsFor(room, 'white'))).toEqual(['Cerrar sala']);
    expect(labelsOf(await buttonsFor(room, 'black'))).toEqual([]);
  });

  it('lets a player claim the win only when the rival runs out of time', async () => {
    expect(labelsOf(await buttonsFor(gameWith({}), 'black', 300_000))).toEqual(['Rendirse', 'Reclamar victoria por tiempo']);
    expect(labelsOf(await buttonsFor(gameWith({}), 'white', 300_000))).toEqual(['Rendirse']);
  });

  it('never offers to claim the time in a game without limit', async () => {
    const clock = { limitSeconds: null, whiteRemainingMillis: 0, blackRemainingMillis: 0, turnStartedAt: null };

    expect(labelsOf(await buttonsFor(gameWith({ clock }), 'black'))).toEqual(['Rendirse']);
  });

  it('shows nothing once the game is over', async () => {
    expect(labelsOf(await buttonsFor(gameWith({ status: 'CHECKMATE' }), 'white'))).toEqual([]);
  });

  it('tells which button was pressed', async () => {
    const fixture = await buttonsFor(gameWith({}), 'white');
    const pressed: GameButtonAction[] = [];
    fixture.componentInstance.pressed.subscribe((action) => pressed.push(action));

    fixture.nativeElement.querySelector('button').click();

    expect(pressed).toEqual(['resign']);
  });
});
