import { firstValueFrom } from 'rxjs';
import { MockPlayerService } from './mock-player-service';

describe('MockPlayerService', () => {
  it('names each player after its id, as the mock sessions do', async () => {
    const service = new MockPlayerService();

    expect(await firstValueFrom(service.player('ana'))).toEqual({ id: 'ana', username: 'ana', guest: false });
    expect((await firstValueFrom(service.player('invitado_3'))).guest).toBe(true);
  });
});
