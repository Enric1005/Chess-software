import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MockMatchService } from '../../adapters/mock-match-service';
import { MockPlayerService } from '../../adapters/mock-player-service';
import { playerService } from '../../ports/player-service';
import { Role } from '../../domain/session';
import { matchService } from '../../ports/match-service';
import { CurrentSession } from '../../session/current-session';
import { failingMatchService } from '../../testing/failing-match-service';
import { matchWith } from '../../testing/matches';
import { MatchService } from '../../ports/match-service';
import { HistoryPage } from './history-page';

describe('HistoryPage', () => {
  async function pageFor(playerId: string | null, service: MatchService): Promise<ComponentFixture<HistoryPage>> {
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: matchService, useValue: service }, { provide: playerService, useClass: MockPlayerService }] });
    const role: Role = playerId === null ? 'SPECTATOR' : 'PLAYER';
    TestBed.inject(CurrentSession).start({ token: 't', accountId: 'cuenta', playerId, role, expiresAt: null });
    const fixture = TestBed.createComponent(HistoryPage);
    await fixture.whenStable();
    return fixture;
  }

  function serviceWithTwoGames(): MockMatchService {
    const service = new MockMatchService();
    service.archive(matchWith({ gameId: 'game-1', result: 'BLACK_WINS', endReason: 'CHECKMATE' }));
    service.archive(matchWith({ gameId: 'game-2', result: 'DRAW', endReason: 'STALEMATE', moveCount: 1 }));
    return service;
  }

  afterEach(() => TestBed.inject(CurrentSession).end());

  it('lists the finished games of the player with their result', async () => {
    const page = await pageFor('ana', serviceWithTwoGames());
    const rows: HTMLElement[] = Array.from(page.nativeElement.querySelectorAll('.match'));

    expect(rows.map((row) => row.querySelector('.result')?.textContent)).toEqual(['Tablas por ahogado', 'Perdida por jaque mate']);
    expect(rows[0].querySelector('.details')?.textContent).toContain('Con blancas contra luis · 1 jugada · ');
    expect(rows[1].classList).toContain('lost');
    expect(rows[1].querySelector('a')?.getAttribute('href')).toBe('/history/game-1');
  });

  it('says when there are no games yet', async () => {
    const page = await pageFor('eva', serviceWithTwoGames());

    expect(page.nativeElement.querySelector('.empty')?.textContent).toContain('Todavía no has terminado ninguna partida');
  });

  it('shows the reason when the games cannot be loaded', async () => {
    const page = await pageFor('ana', failingMatchService('Sin conexión'));

    expect(page.nativeElement.querySelector('.failure')?.textContent).toBe('Sin conexión');
    expect(page.nativeElement.querySelector('.empty')).toBeNull();
  });

  it('tells a spectator there is no history', async () => {
    const page = await pageFor(null, serviceWithTwoGames());

    expect(page.nativeElement.querySelector('.hint')?.textContent).toContain('no tienes historial');
  });
});
