export type Role = 'PLAYER' | 'SPECTATOR';

export interface Session {
  readonly token: string;
  readonly accountId: string | null;
  readonly playerId: string | null;
  readonly role: Role;
  readonly expiresAt: string | null;
}

export interface Credentials {
  readonly login: string;
  readonly password: string;
}

export interface Registration {
  readonly firstName: string;
  readonly lastName: string;
  readonly birthDate: string;
  readonly email: string;
  readonly username: string;
  readonly password: string;
  readonly role: Role;
}

export function canPlay(session: Session): boolean {
  return session.playerId !== null;
}

export function hasAccount(session: Session): boolean {
  return session.accountId !== null;
}

export function hasExpired(session: Session, now: number): boolean {
  return session.expiresAt !== null && Date.parse(session.expiresAt) <= now;
}
