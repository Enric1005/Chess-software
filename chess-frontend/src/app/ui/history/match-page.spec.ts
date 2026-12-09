import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MockMatchService, mockMissingMatchReason } from '../../adapters/mock-match-service';
import { MockPlayerService } from '../../adapters/mock-player-service';
import { playerService } from '../../ports/player-service';
import { matchService } from '../../ports/match-service';
import { CurrentSession } from '../../session/current-session';
import { matchWith } from '../../testing/matches';
import { MatchPage } from './match-page';

describe('MatchPage', () => {
  async function pageOf(gameId: string, viewer: string): Promise<ComponentFixture<MatchPage>> {
    const service = new MockMatchService();
    service.archive(matchWith({}));
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: matchService, useValue: service }, { provide: playerService, useClass: MockPlayerService }] });
    TestBed.inject(CurrentSession).start({ token: 't', accountId: null, playerId: viewer, role: 'PLAYER', expiresAt: null });
    const fixture = TestBed.createComponent(MatchPage);
    fixture.componentRef.setInput('id', gameId);
    await fixture.whenStable();
    return fixture;
  }

  async function press(fixture: ComponentFixture<MatchPage>, label: string): Promise<void> {
    const buttons: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('button'));
    buttons.find((button) => button.textContent?.includes(label))?.click();
    await fixture.whenStable();
  }

  function textOf(fixture: ComponentFixture<MatchPage>, selector: string): string {
    return fixture.nativeElement.querySelector(selector)?.textContent ?? '';
  }

  afterEach(() => TestBed.inject(CurrentSession).end());

  it('starts at the initial position with the result for the player', async () => {
    const page = await pageOf('game-1', 'luis');

    expect(textOf(page, '.status')).toBe('Ganada por jaque mate');
    expect(textOf(page, '.position')).toBe('Posición inicial');
    expect(textOf(page, '.players')).toContain('ana (blancas) contra luis (negras)');
  });

  it('goes through the game move by move', async () => {
    const page = await pageOf('game-1', 'ana');

    await press(page, 'Siguiente');
    expect(textOf(page, '.position')).toBe('Jugada 1 de 4: f2-f3');
    await press(page, 'Final');
    expect(textOf(page, '.position')).toBe('Jugada 4 de 4: d8-h4');
    await press(page, 'Anterior');
    expect(textOf(page, '.position')).toBe('Jugada 3 de 4: g2-g4');
    await press(page, 'Inicio');
    expect(textOf(page, '.position')).toBe('Posición inicial');
  });

  it('cannot go before the start nor past the end', async () => {
    const page = await pageOf('game-1', 'ana');
    const disabledLabels = (): string[] =>
      Array.from<HTMLButtonElement>(page.nativeElement.querySelectorAll('button:disabled')).map((button) => button.textContent ?? '');

    expect(disabledLabels()).toEqual(['⏮ Inicio', '◀ Anterior']);
    await press(page, 'Final');
    expect(disabledLabels()).toEqual(['Siguiente ▶', 'Final ⏭']);
  });

  it('explains when the game cannot be shown', async () => {
    const page = await pageOf('game-9', 'ana');

    expect(textOf(page, '.failure')).toBe(mockMissingMatchReason);
  });
});
