import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { Meets } from './core/meets';
import type { Meet, Pass } from './core/models';
import { hills, past, setup, summer, trackDay, waiting, withOpala } from './testing';

async function open(season: Meet[] = [summer, hills, past], passes: Pass[] = [], dare = false) {
  localStorage.setItem('garagem-encontros:credenciais', JSON.stringify(passes.map(({ id }) => id)));
  const tools = setup(dare);
  const fixture = TestBed.createComponent(App);
  await tools.answer(season, passes);
  await fixture.whenStable();
  const page: HTMLElement = fixture.nativeElement;
  const button = (text: string | RegExp) => [...page.querySelectorAll('button')].find((item) => (typeof text === 'string' ? item.textContent.trim() === text : text.test(item.textContent)))!;
  const click = async (text: string | RegExp) => { button(text).click(); await tools.settle(); await fixture.whenStable(); };
  const type = (selector: string, value: string) => {
    const field = page.querySelector<HTMLInputElement>(selector)!;
    field.value = value;
    field.dispatchEvent(new Event('input'));
  };
  const text = (selector: string) => page.querySelector(selector)?.textContent.trim() ?? '';
  return { ...tools, fixture, page, button, click, type, text, meets: TestBed.inject(Meets) };
}

describe('temporada', () => {
  afterEach(() => localStorage.clear());

  it('mostra o que vem pela frente e abre no encontro mais próximo', async () => {
    const { page, text } = await open();
    expect(page.querySelectorAll('.gates li')).toHaveLength(2);
    expect(text('.board h2')).toBe('Track day de verão');
    expect(text('.board__seats')).toBe('Restam 9 vagas de 40');
    expect(page.querySelectorAll('app-seats .taken')).toHaveLength(31);
  });

  it('troca de encontro pelo circuito e avisa quando lotou', async () => {
    const { click, text, button } = await open();
    await click(/Subida da serra/);
    expect(text('.board h2')).toBe('Subida da serra');
    expect(button('Sem vagas').disabled).toBe(true);
    expect(button('Este encontro lotou').disabled).toBe(true);
  });

  it('destaca um tipo e leva até o primeiro dele', async () => {
    const { page, fixture, text } = await open();
    page.querySelectorAll<HTMLInputElement>('input[name="category"]')[2].dispatchEvent(new Event('change'));
    await fixture.whenStable();
    expect(text('.board h2')).toBe('Subida da serra');
    expect(page.querySelectorAll('.gate--off')).toHaveLength(1);
  });

  it('sem nada marcado, convida a marcar', async () => {
    const { text } = await open([]);
    expect(text('.board h2')).toBe('Nenhum encontro marcado');
  });
});

describe('credencial', () => {
  afterEach(() => localStorage.clear());

  it('confere o formulário antes de mandar', async () => {
    const { http, click, type, text } = await open();
    type('#pass-name', 'Bi');
    type('#pass-email', 'sem arroba');
    await click('Confirmar presença');
    expect(text('#pass-name-wrong')).toBe('Escreva pelo menos três letras.');
    expect(text('#pass-email-wrong')).toBe('Confira o e-mail.');
    http.verify();
  });

  it('inscreve, espera a Locadora e recebe o carro', async () => {
    const { http, click, type, text, answer, settle, fixture, meets } = await open();
    type('#pass-name', 'Marina Duarte');
    type('#pass-email', 'marina@email.com');
    await fixture.whenStable();
    expect(text('.card__screen')).toBe('Marina');

    await click('Confirmar presença');
    const request = http.expectOne('/events/1/registrations');
    expect(request.request.body).toEqual({ attendeeName: 'Marina Duarte', email: 'marina@email.com', needsCar: true, preferredCategory: null });
    request.flush(waiting);
    await settle();
    await answer([waiting.event, hills], [waiting]);
    await fixture.whenStable();
    expect(text('.card__state strong')).toBe('Escolhendo o carro');
    expect(localStorage.getItem('garagem-encontros:credenciais')).toBe('["abc"]');

    const refreshed = meets.refresh();
    await answer([waiting.event, hills], [withOpala]);
    await refreshed;
    await fixture.whenStable();
    expect(text('.card__state strong')).toBe('Você vai com o Opala');
    expect(text('.card__plate')).toBe('DEF 5678');
  });

  it('mostra a recusa quando a última vaga foi embora', async () => {
    const { http, click, type, text, settle, fixture, answer } = await open();
    type('#pass-name', 'Marina Duarte');
    type('#pass-email', 'marina@email.com');
    await click('Confirmar presença');
    http.expectOne('/events/1/registrations').flush({ message: 'Event is full' }, { status: 409, statusText: 'Conflict' });
    await settle();
    await answer([{ ...summer, registrations: 40 }, hills]);
    await fixture.whenStable();
    expect(text('.notice')).toBe('Este encontro acabou de lotar.');
    expect(text('form .campo__erro[role="alert"]')).toBe('Este encontro acabou de lotar.');
    expect(text('.card__state strong')).toBe('Credencial barrada');
    expect(text('.card__stamp')).toBe('Lotado');

    // Mudou o rascunho: a credencial volta a ser só um rascunho.
    type('#pass-name', 'Outra Pessoa');
    await fixture.whenStable();
    expect(text('.card__state strong')).toBe('Rascunho');
  });

  it('lembra das credenciais e esquece as que não existem mais', async () => {
    localStorage.setItem('garagem-encontros:credenciais', '["abc","sumiu"]');
    const { http, settle } = setup();
    const fixture = TestBed.createComponent(App);
    http.expectOne('/events').flush([summer]);
    http.expectOne('/categories').flush([trackDay]);
    await settle();
    http.expectOne('/registrations/abc').flush(withOpala);
    http.expectOne('/registrations/sumiu').flush({ message: 'Registration not found' }, { status: 404, statusText: 'Not Found' });
    await settle();
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelectorAll('.mine li')).toHaveLength(1);
    expect(localStorage.getItem('garagem-encontros:credenciais')).toBe('["abc"]');
  });
});

describe('desafio do portfólio', () => {
  afterEach(() => localStorage.clear());

  it('abre no encontro lotado, com a ficha pronta, e deixa tentar', async () => {
    const { http, click, text, settle, fixture, button, page, answer } = await open([summer, hills], [], true);
    expect(text('.board h2')).toBe('Subida da serra');
    expect(text('.board__seats')).toContain('Lotado, 18 de 18');
    expect(button('Quero ir mesmo assim').disabled).toBe(false);
    expect(page.querySelector<HTMLInputElement>('#pass-name')!.value.length).toBeGreaterThan(3);

    await click('Confirmar presença');
    http.expectOne('/events/4/registrations').flush({ message: 'Event is full' }, { status: 409, statusText: 'Conflict' });
    await settle();
    await answer([summer, hills]);
    await fixture.whenStable();
    expect(text('.card__state strong')).toBe('Credencial barrada');
  });

  it('não mistura as credenciais do desafio com as que a pessoa já tinha', async () => {
    localStorage.setItem('garagem-encontros:credenciais', '["abc"]');
    const { http } = setup(true);
    TestBed.inject(Meets).refresh();
    http.expectOne('/events').flush([summer]);
    http.expectOne('/categories').flush([trackDay]);
    http.verify();
    expect(localStorage.getItem('garagem-encontros:credenciais')).toBe('["abc"]');
  });
});

describe('editor', () => {
  it('muda um encontro e mostra o erro do campo que a API recusou', async () => {
    const { http, click, type, text, settle, fixture, page, answer } = await open();
    await click('Editar');
    expect(page.querySelector<HTMLInputElement>('#meet-name')!.value).toBe('Track day de verão');
    type('#meet-capacity', '10');
    await click('Salvar mudanças');
    const refused = http.expectOne({ method: 'PUT', url: '/events/1' });
    expect(refused.request.body).toMatchObject({ name: 'Track day de verão', eventDate: summer.eventDate, capacity: 10, categoryIds: [1] });
    refused.flush({ message: 'Validation failed', errors: { capacity: 'Capacity must cover the 31 people already registered' } }, { status: 400, statusText: 'Bad Request' });
    await settle();
    await fixture.whenStable();
    expect(text('#meet-capacity-wrong')).toContain('Já são 31 pessoas inscritas');

    type('#meet-capacity', '60');
    await click('Salvar mudanças');
    http.expectOne({ method: 'PUT', url: '/events/1' }).flush({ ...summer, capacity: 60 });
    await settle();
    await answer([{ ...summer, capacity: 60 }]);
    await fixture.whenStable();
    expect(text('.notice')).toBe('Track day de verão foi atualizado.');
    expect(page.querySelector('dialog')!.open).toBe(false);
  });

  it('pergunta antes de tirar da temporada', async () => {
    const { http, click, settle, answer, text, fixture } = await open();
    await click('Tirar da temporada');
    await click('Tirar');
    http.expectOne({ method: 'DELETE', url: '/events/1' }).flush(null);
    await settle();
    await answer([hills]);
    await fixture.whenStable();
    expect(text('.board h2')).toBe('Subida da serra');
  });
});
