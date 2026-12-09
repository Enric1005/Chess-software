import { firstValueFrom } from 'rxjs';
import { matchWith } from '../testing/matches';
import { MockMatchService, mockMissingMatchReason } from './mock-match-service';

describe('MockMatchService', () => {
  let service: MockMatchService;

  beforeEach(() => {
    service = new MockMatchService();
    service.archive(matchWith({ gameId: 'game-1' }));
    service.archive(matchWith({ gameId: 'game-2', whitePlayerId: 'eva' }));
  });

  it('lists the games of a player, the latest first and without moves', async () => {
    const matches = await firstValueFrom(service.playerMatches('luis'));

    expect(matches.map((match) => match.gameId)).toEqual(['game-2', 'game-1']);
    expect(matches[0]).not.toHaveProperty('moves');
    expect(await firstValueFrom(service.playerMatches('ana'))).toHaveLength(1);
  });

  it('gives a game with its moves or says it does not exist', async () => {
    expect((await firstValueFrom(service.match('game-1'))).moves).toHaveLength(4);
    await expect(firstValueFrom(service.match('game-9'))).rejects.toThrow(mockMissingMatchReason);
  });
});
