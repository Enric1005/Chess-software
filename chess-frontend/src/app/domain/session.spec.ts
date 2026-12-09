import { Session, canPlay, hasAccount, hasExpired } from './session';

describe('Session', () => {
  const guest: Session = { token: 't-1', accountId: null, playerId: 'guest-1', role: 'PLAYER', expiresAt: null };
  const spectator: Session = { token: 't-2', accountId: 'account-1', playerId: null, role: 'SPECTATOR', expiresAt: '2026-12-15T10:00:00Z' };

  it('lets play only to whoever has a player', () => {
    expect(canPlay(guest)).toBe(true);
    expect(canPlay(spectator)).toBe(false);
  });

  it('knows that guests have no account', () => {
    expect(hasAccount(guest)).toBe(false);
    expect(hasAccount(spectator)).toBe(true);
  });

  it('expires at its time and never for a guest', () => {
    expect(hasExpired(spectator, Date.parse('2026-12-15T09:59:59Z'))).toBe(false);
    expect(hasExpired(spectator, Date.parse('2026-12-15T10:00:00Z'))).toBe(true);
    expect(hasExpired(guest, Date.parse('2100-01-01T00:00:00Z'))).toBe(false);
  });
});
