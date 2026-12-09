import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockMatchService, mockMissingMatchReason } from '../adapters/mock-match-service';
import { matchService } from '../ports/match-service';
import { matchWith } from '../testing/matches';
import { ReplayMatch } from './replay-match';

describe('ReplayMatch', () => {
  let service: MockMatchService;
  let replay: ReplayMatch;

  beforeEach(() => {
    service = new MockMatchService();
    TestBed.configureTestingModule({ providers: [{ provide: matchService, useValue: service }] });
    replay = TestBed.inject(ReplayMatch);
  });

  it('loads the game with all its moves', async () => {
    service.archive(matchWith({}));

    const loaded = await firstValueFrom(replay.load('game-1'));

    expect(loaded.match?.moves).toHaveLength(4);
    expect(loaded.failure).toBeNull();
  });

  it('gives the reason when the game is not there', async () => {
    expect(await firstValueFrom(replay.load('game-9'))).toEqual({ match: null, failure: mockMissingMatchReason });
  });
});
