import { Registration } from '../domain/session';

export function registrationWith(changes: Partial<Registration>): Registration {
  return {
    firstName: 'Ana',
    lastName: 'Pérez',
    birthDate: '2005-03-27',
    email: 'ana@correo.es',
    username: 'ana',
    password: '12345678',
    role: 'PLAYER',
    ...changes,
  };
}
