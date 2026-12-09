import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockMatchService } from '../adapters/mock-match-service';
import { MatchService, matchService } from '../ports/match-service';
import { failingMatchService } from '../testing/failing-match-service';
import { matchWith } from '../testing/matches';
import { ListMatches } from './list-matches';

describe('ListMatches', () => {
  function listWith(service: MatchService): ListMatches {
    TestBed.configureTestingModule({ providers: [{ provide: matchService, useValue: service }] });
    return TestBed.inject(ListMatches);
  }

  it('lists the finished games of the player', async () => {
    const service = new MockMatchService();
    service.archive(matchWith({}));

    const list = await firstValueFrom(listWith(service).of('ana'));

    expect(list.matches.map((match) => match.gameId)).toEqual(['game-1']);
    expect(list.failure).toBeNull();
  });

  it('keeps going with the reason when the games cannot be loaded', async () => {
    const list = await firstValueFrom(listWith(failingMatchService('Sin conexión')).of('ana'));

    expect(list).toEqual({ matches: [], failure: 'Sin conexión' });
  });
});
