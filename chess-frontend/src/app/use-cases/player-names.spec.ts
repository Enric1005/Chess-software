import { TestBed } from '@angular/core/testing';
import { firstValueFrom, throwError } from 'rxjs';
import { MockPlayerService } from '../adapters/mock-player-service';
import { unknownPlayerName } from '../domain/player';
import { playerService } from '../ports/player-service';
import { PlayerNames } from './player-names';

describe('PlayerNames', () => {
  let service: MockPlayerService;
  let names: PlayerNames;

  beforeEach(() => {
    service = new MockPlayerService();
    TestBed.configureTestingModule({ providers: [{ provide: playerService, useValue: service }] });
    names = TestBed.inject(PlayerNames);
  });

  it('gives the name of a player, marking the guests', async () => {
    expect(await firstValueFrom(names.nameOf('ana'))).toBe('ana');
    expect(await firstValueFrom(names.nameOf('invitado_3'))).toBe('invitado_3 (invitado)');
  });

  it('asks for each player only once', async () => {
    const asked = vi.spyOn(service, 'player');

    await firstValueFrom(names.nameOf('ana'));
    await firstValueFrom(names.nameOf('ana'));

    expect(asked).toHaveBeenCalledTimes(1);
  });

  it('shows a plain name when the player cannot be loaded and tries again later', async () => {
    const asked = vi.spyOn(service, 'player').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));

    expect(await firstValueFrom(names.nameOf('ana'))).toBe(unknownPlayerName);
    expect(await firstValueFrom(names.nameOf('ana'))).toBe('ana');
    expect(asked).toHaveBeenCalledTimes(2);
  });
});
