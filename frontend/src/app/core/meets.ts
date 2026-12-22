import { HttpClient, type HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { firstValueFrom, forkJoin } from 'rxjs';
import type { Category, FieldErrors, Meet, MeetRequest, Pass, PassRequest } from './models';
import { daysUntil, translate } from './text';
import { DARE, listen } from './transport';

const STORAGE_KEY = 'garagem-encontros:credenciais';

export interface Notice { text: string; tone: 'good' | 'bad' }
/** Deu certo com uma resposta, ou deu errado com o que mostrar em cada campo. */
export type Outcome<T> = { ok: true; value: T } | { ok: false; errors: FieldErrors };

const remembered = (): string[] => {
  try {
    const saved: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]');
    return Array.isArray(saved) ? saved.filter((id) => typeof id === 'string') : [];
  } catch {
    return [];
  }
};

/** Estado da temporada e tudo o que a tela pede para a API. */
@Injectable({ providedIn: 'root' })
export class Meets {
  private readonly http = inject(HttpClient);
  private readonly dare = inject(DARE); // no desafio nada fica guardado, nem aparece o que já estava
  private readonly passIds = signal(this.dare ? [] : remembered());

  private readonly all = signal<Meet[]>([]);
  readonly categories = signal<Category[]>([]);
  readonly passes = signal<Pass[]>([]);
  readonly ready = signal(false);
  readonly notice = signal<Notice | null>(null);

  /** O que ainda vem pela frente, do mais próximo ao mais distante. */
  readonly season = computed(() => this.all().filter((meet) => daysUntil(meet.eventDate) >= 0));

  readonly selectedId = signal<number | null>(null);
  readonly selected = computed(() => this.season().find((meet) => meet.id === this.selectedId()) ?? this.season()[0]);

  /** Credencial aberta. Sem escolha, a mais nova. */
  readonly passId = signal<string | null>(null);
  readonly pass = computed(() => this.passes().find((pass) => pass.id === this.passId()));

  async open(): Promise<void> {
    await this.refresh();
    // O desafio do portfólio começa no encontro que lotou.
    if (this.dare) this.selectedId.set(this.season().find((meet) => meet.registrations >= meet.capacity)?.id ?? null);
    let timer: ReturnType<typeof setTimeout> | undefined;
    // Várias mudanças seguidas viram uma busca só.
    listen(() => { clearTimeout(timer); timer = setTimeout(() => this.refresh(), 60); });
  }

  async refresh(): Promise<void> {
    const answer = await this.ask<{ meets: Meet[]; categories: Category[] }>(forkJoin({ meets: this.http.get<Meet[]>('/events'), categories: this.http.get<Category[]>('/categories') }));
    if (!answer.ok) return;
    this.all.set(answer.value.meets);
    this.categories.set(answer.value.categories);
    await this.refreshPasses();
    this.ready.set(true);
  }

  async join(meet: Meet, request: PassRequest): Promise<Outcome<Pass>> {
    const answer = await this.ask(this.http.post<Pass>(`/events/${meet.id}/registrations`, request));
    if (answer.ok) {
      this.remember([answer.value.id, ...this.passIds()]);
      this.passes.update((passes) => [answer.value, ...passes]);
      this.passId.set(answer.value.id);
      this.notice.set(null);
      await this.refresh();
    } else if (Object.keys(answer.errors).length === 0) {
      await this.refresh(); // a tela estava atrasada: mostra as vagas de agora
    }
    return answer;
  }

  async leave(pass: Pass): Promise<boolean> {
    const answer = await this.ask(this.http.delete(`/registrations/${pass.id}`));
    await this.refresh();
    return answer.ok;
  }

  /** Tira da lista deste navegador uma credencial que já foi cancelada. */
  forget(pass: Pass): void {
    this.remember(this.passIds().filter((id) => id !== pass.id));
    this.passes.update((passes) => passes.filter(({ id }) => id !== pass.id));
    this.passId.set(null);
  }

  async save(request: MeetRequest, id?: number): Promise<Outcome<Meet>> {
    const answer = await this.ask(id ? this.http.put<Meet>(`/events/${id}`, request) : this.http.post<Meet>('/events', request));
    if (answer.ok) {
      this.notice.set({ text: `${answer.value.name} ${id ? 'foi atualizado.' : 'entrou na temporada.'}`, tone: 'good' });
      await this.refresh();
      this.selectedId.set(answer.value.id);
    }
    return answer;
  }

  async remove(meet: Meet): Promise<boolean> {
    const answer = await this.ask(this.http.delete(`/events/${meet.id}`));
    if (answer.ok) this.notice.set({ text: `${meet.name} saiu da temporada. Quem tinha carro reservado foi avisado.`, tone: 'good' });
    await this.refresh();
    return answer.ok;
  }

  private async refreshPasses(): Promise<void> {
    const found = await Promise.all(this.passIds().map((id) => firstValueFrom(this.http.get<Pass>(`/registrations/${id}`))
      // Só some da lista quando a API diz que não existe. Fora do ar, fica como estava.
      .catch(({ status }: HttpErrorResponse) => (status === 404 ? null : this.passes().find((pass) => pass.id === id)))));
    this.remember(this.passIds().filter((_, i) => found[i] !== null));
    this.passes.set(found.filter((pass) => !!pass));
  }

  private remember(ids: string[]): void {
    this.passIds.set(ids);
    if (this.dare) return;
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(ids));
    } catch {
      // Sem localStorage, como na navegação privada: só não é lembrado.
    }
  }

  /** Faz o pedido e transforma o erro em frase. Erro de campo volta para o formulário. */
  private async ask<T>(request: Parameters<typeof firstValueFrom<T>>[0]): Promise<Outcome<T>> {
    try {
      return { ok: true, value: await firstValueFrom(request) };
    } catch (failure) {
      const { status, error } = failure as HttpErrorResponse;
      const errors: FieldErrors = Object.fromEntries(Object.entries<string>(error?.errors ?? {}).map(([field, message]) => [field, translate(message)]));
      if (Object.keys(errors).length === 0) {
        this.notice.set({ tone: 'bad', text: status === 503 ? 'Os Encontros estão desligados na central da coruja. Ligue por lá para continuar.' : translate(error?.message ?? '') });
      }
      return { ok: false, errors };
    }
  }
}
