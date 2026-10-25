export type Role = 'USER' | 'HOST' | 'ADMIN';

export interface Game {
  id: number;
  name: string;
}

export interface UserMe {
  accountId: number;
  username: string;
  firstName?: string;
  lastName?: string;
  city?: string;
  photoPath?: string;
  favoriteGames: Game[];
}

export interface HostMe {
  accountId: number;
  firstName: string;
  lastName: string;
  birthDate: string;
  storeName: string;
  city: string;
  address: string;
  taxCode: string;
  phone: string;
}

export type Me = UserMe | HostMe;

export interface EventItem {
  id: number;
  title: string;
  description?: string;
  dateTime: string;
  city: string;
  address: string;
  price: number;
  maxParticipants: number;
  attendeesCount: number;
  photoPath?: string;
  gameId?: number;
  gameName?: string;
  hostAccountId: number;
  storeName: string;
}

export interface Attendee {
  accountId: number;
  username: string;
  firstName?: string;
  lastName?: string;
  signedAt: string;
}

export interface SignupItem {
  eventId: number;
  eventTitle: string;
  eventDateTime: string;
  storeName: string;
  city: string;
  priceAtSignup: number;
}
