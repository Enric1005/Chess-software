import { firstValueFrom } from 'rxjs';
import { registrationWith } from '../testing/registrations';
import { MockAccountService, mockUsernameTakenReason, mockWrongCredentialsReason } from './mock-account-service';

describe('MockAccountService', () => {
  let service: MockAccountService;

  beforeEach(async () => {
    service = new MockAccountService();
    await firstValueFrom(service.register(registrationWith({})));
  });

  it('signs in with the username or the email', async () => {
    const byUsername = await firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }));
    const byEmail = await firstValueFrom(service.signIn({ login: 'ana@correo.es', password: '12345678' }));

    expect(byUsername.accountId).toBe(byEmail.accountId);
    expect(byUsername.playerId).toBe('ana');
    expect(service.isOpen(byUsername.token)).toBe(true);
  });

  it('rejects a wrong password and a taken username', async () => {
    await expect(firstValueFrom(service.signIn({ login: 'ana', password: 'otra' }))).rejects.toThrow(mockWrongCredentialsReason);
    await expect(firstValueFrom(service.register(registrationWith({ email: 'otra@correo.es' })))).rejects.toThrow(mockUsernameTakenReason);
  });

  it('gives no player to a spectator', async () => {
    await firstValueFrom(service.register(registrationWith({ username: 'eva', email: 'eva@correo.es', role: 'SPECTATOR' })));

    const session = await firstValueFrom(service.signIn({ login: 'eva', password: '12345678' }));

    expect(session.playerId).toBeNull();
    expect(session.role).toBe('SPECTATOR');
  });

  it('enters a guest without account', async () => {
    const session = await firstValueFrom(service.enterAsGuest());

    expect(session.accountId).toBeNull();
    expect(session.playerId).toMatch(/^invitado_/);
  });

  it('closes sessions and deletes accounts', async () => {
    const session = await firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }));

    await firstValueFrom(service.signOut(session.token));
    await firstValueFrom(service.deleteAccount(session.accountId ?? ''));

    expect(service.isOpen(session.token)).toBe(false);
    await expect(firstValueFrom(service.signIn({ login: 'ana', password: '12345678' }))).rejects.toThrow(mockWrongCredentialsReason);
  });
});
