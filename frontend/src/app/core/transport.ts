import { HttpErrorResponse, type HttpInterceptorFn, type HttpRequest, HttpResponse } from '@angular/common/http';
import { InjectionToken } from '@angular/core';
import { from } from 'rxjs';

declare global {
  interface Window {
    GARAGEM?: { api?: string; central?: string; links?: Record<string, string> };
  }
}

interface DemoEngine {
  request(system: string, path: string, options?: RequestInit): Promise<Response>;
  subscribe(listener: () => void): () => void;
}

const { api, central = 'https://gabrielcoruja.github.io/garagem-central/', links } = window.GARAGEM ?? {};
const centralUrl = new URL(central, document.baseURI);

export const systemUrl = (name: string, folder: string) => links?.[name] ?? new URL(`../${folder}/`, centralUrl).href;

/** Sem endereço de API, os quatro sistemas rodam no navegador, com as mesmas rotas e regras. */
let engine: Promise<DemoEngine> | undefined;
const demo = () => {
  const url = new URL('demo/garage.js', centralUrl).href;
  engine ??= import(/* @vite-ignore */ url) as Promise<DemoEngine>;
  return engine;
};

async function askDemo(request: HttpRequest<unknown>): Promise<HttpResponse<unknown>> {
  const headers = Object.fromEntries(request.headers.keys().map((name) => [name, request.headers.get(name) ?? '']));
  const body = request.body === null ? undefined : JSON.stringify(request.body);
  const response = await (await demo()).request('meets', request.urlWithParams, { method: request.method, headers, body });
  const answer = response.status === 204 ? null : await response.json();
  const { status } = response;
  if (!response.ok) throw new HttpErrorResponse({ status, error: answer, url: request.url });
  return new HttpResponse({ status, body: answer, url: request.url });
}

/** Leva cada pedido para a API de verdade ou para a demonstração. O resto do sistema não sabe a diferença. */
export const garageTransport: HttpInterceptorFn = (request, next) =>
  api ? next(request.clone({ url: api + request.url })) : from(askDemo(request));

/** Chama `listener` quando algo muda no servidor, nesta tela ou em outra. */
export function listen(listener: () => void): () => void {
  if (api) {
    const source = new EventSource(`${api}/stream`);
    source.onmessage = listener;
    return () => source.close();
  }
  let stop: () => void = () => undefined;
  let closed = false;
  demo().then((garage) => { if (!closed) stop = garage.subscribe(listener); }).catch(() => undefined);
  return () => { closed = true; stop(); };
}

export const isDemo = !api;
/** Desafio do portfólio: "?desafio" no endereço, só na demonstração. */
export const DARE = new InjectionToken<boolean>('desafio', { providedIn: 'root', factory: () => isDemo && new URLSearchParams(location.search).has('desafio') });
