export interface Category { id: number; name: string }

export interface Meet {
  id: number;
  name: string;
  description: string;
  /** Dia e hora do lugar do encontro, sem fuso: 2027-01-02T08:00:00 */
  eventDate: string;
  location: string;
  capacity: number;
  registrations: number;
  categories: Category[];
}

export interface MeetRequest {
  name: string;
  description: string;
  eventDate: string;
  location: string;
  capacity: number;
  categoryIds: number[];
}

export type CarCategory = 'compact' | 'sedan' | 'coupe' | 'van' | 'round';

export interface PassRequest {
  attendeeName: string;
  email: string;
  needsCar: boolean;
  preferredCategory: CarCategory | null;
}

/** A inscrição, que na tela vira uma credencial. */
export interface Pass extends PassRequest {
  id: string;
  eventId: number;
  status: 'CONFIRMED' | 'WAITING_CAR' | 'WITHOUT_CAR' | 'CANCELLED';
  car: { licensePlateId: string; name: string } | null;
  reason: string | null;
  createdAt: string;
  event: Meet;
}

/** Mensagens de erro por campo, já em português. */
export type FieldErrors = Record<string, string>;
