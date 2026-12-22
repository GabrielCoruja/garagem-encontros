import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideZonelessChangeDetection } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import type { Category, Meet, Pass } from './core/models';
import { DARE } from './core/transport';
import { today } from './core/text';

export const trackDay: Category = { id: 1, name: 'Track day' };
export const trip: Category = { id: 4, name: 'Passeio' };

/** Data no formato da API, contando a partir de hoje. */
export const inDays = (days: number, hour = 8) => {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return `${today(date).slice(0, 10)}T${String(hour).padStart(2, '0')}:00:00`;
};

export const summer: Meet = { id: 1, name: 'Track day de verão', description: 'Pista livre.', eventDate: inDays(11), location: 'Autódromo da Serra', capacity: 40, registrations: 31, categories: [trackDay] };
export const hills: Meet = { id: 4, name: 'Subida da serra', description: '', eventDate: inDays(47, 7), location: 'Mirante Norte', capacity: 18, registrations: 18, categories: [trip] };
export const past: Meet = { ...summer, id: 9, name: 'Encontro de ontem', eventDate: inDays(-1) };

export const waiting: Pass = {
  id: 'abc', eventId: 1, attendeeName: 'Marina Duarte', email: 'marina@email.com', needsCar: true, preferredCategory: 'coupe',
  status: 'WAITING_CAR', car: null, reason: null, createdAt: new Date().toISOString(), event: { ...summer, registrations: 32 },
};
export const withOpala: Pass = { ...waiting, status: 'CONFIRMED', car: { licensePlateId: 'DEF-5678', name: 'Opala' } };

/** Prepara a API de mentira. `answer` responde às buscas que a tela faz a cada mudança. */
export function setup(dare = false) {
  TestBed.configureTestingModule({ providers: [provideZonelessChangeDetection(), provideHttpClient(), provideHttpClientTesting(), { provide: DARE, useValue: dare }] });
  const http = TestBed.inject(HttpTestingController);
  const settle = () => new Promise((resolve) => { setTimeout(resolve, 5); });
  const answer = async (meets: Meet[], passes: Pass[] = []) => {
    http.expectOne('/events').flush(meets);
    http.expectOne('/categories').flush([trackDay, trip]);
    await settle();
    passes.forEach((pass) => http.expectOne(`/registrations/${pass.id}`).flush(pass));
    await settle();
  };
  return { http, settle, answer };
}
