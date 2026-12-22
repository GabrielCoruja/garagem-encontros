import type { CarCategory, Pass } from './models';

const FEMININE = new Set(['Kombi', 'Brasilia']);
const SPELLING: Record<string, string> = { Brasilia: 'Brasília' };
const DAY = 86_400_000;

/** O texto da API não tem fuso. Lido e escrito como UTC, o dia nunca escorrega para o vizinho. */
const utc = (local: string) => new Date(`${local.slice(0, 16)}Z`);
const format = (options: Intl.DateTimeFormatOptions) => new Intl.DateTimeFormat('pt-BR', { ...options, timeZone: 'UTC' });
const long = format({ day: 'numeric', month: 'long' });
const weekday = format({ weekday: 'long' });
const month = format({ month: 'short' });

export const carName = (name: string) => SPELLING[name] ?? name;
export const theCar = (name: string) => `${FEMININE.has(name) ? 'a' : 'o'} ${carName(name)}`;
export const capital = (text: string) => text.charAt(0).toUpperCase() + text.slice(1);
export const firstName = (fullname: string) => fullname.trim().split(' ')[0];
export const plate = (id: string) => id.replace('-', ' ');

/** "02 jan", para a placa de LED */
export const ledDay = (iso: string) => `${iso.slice(8, 10)} ${month.format(utc(iso)).replace('.', '')}`;
/** "sábado, 2 de janeiro, às 8h" */
export function fullDate(iso: string): string {
  const [hour, minute] = [Number(iso.slice(11, 13)), iso.slice(14, 16)];
  return `${weekday.format(utc(iso))}, ${long.format(utc(iso))}, às ${hour}h${minute === '00' ? '' : minute}`;
}

/** Hoje, no relógio de quem olha, no mesmo formato da API. */
export function today(now = new Date()): string {
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}:00`;
}

/** Quantas noites faltam. Negativo para o que já passou. */
export const daysUntil = (iso: string, now = today()) =>
  Math.round((utc(`${iso.slice(0, 10)}T00:00`).getTime() - utc(`${now.slice(0, 10)}T00:00`).getTime()) / DAY);

export function countdown(iso: string, now = today()): string {
  const days = daysUntil(iso, now);
  if (days < 0 || iso <= now) return 'já aconteceu';
  if (days === 0) return 'é hoje';
  return days === 1 ? 'é amanhã' : `faltam ${days} dias`;
}

export function placesText(capacity: number, registrations: number): string {
  const free = capacity - registrations;
  if (free <= 0) return `Lotado, ${registrations} de ${capacity}`;
  return `${free === 1 ? 'Resta 1 vaga' : `Restam ${free} vagas`} de ${capacity}`;
}

export const CAR_CATEGORIES: Record<CarCategory, string> = {
  compact: 'Compacto', sedan: 'Sedã', coupe: 'Cupê', van: 'Van', round: 'Redondinho',
};

/** O que a credencial diz sobre a situação da pessoa. */
export function describePass(pass: Pass): { title: string; text: string; tone: 'good' | 'wait' | 'bad' } {
  switch (pass.status) {
    case 'WAITING_CAR':
      return { title: 'Escolhendo o carro', text: 'Sua vaga está garantida. A Locadora está vendo qual carro pode ir.', tone: 'wait' };
    case 'WITHOUT_CAR':
      return { title: 'Vaga garantida, sem carro', text: `${pass.reason ?? 'Não havia carro livre'}. Dá para ir do mesmo jeito.`, tone: 'bad' };
    case 'CANCELLED':
      return { title: 'Inscrição cancelada', text: 'A vaga voltou para o encontro.', tone: 'bad' };
    default:
      return pass.car
        ? { title: `Você vai com ${theCar(pass.car.name)}`, text: 'A Locadora reservou o carro para esse dia.', tone: 'good' }
        : { title: 'Presença confirmada', text: 'Você vai por conta própria.', tone: 'good' };
  }
}

/** A API fala inglês, a tela fala português. */
const MESSAGES: Array<[pattern: RegExp, text: string]> = [
  [/^Event is full$/, 'Este encontro acabou de lotar.'],
  [/^Email already registered/, 'Este e-mail já está inscrito neste encontro.'],
  [/^Event already happened$/, 'Este encontro já aconteceu.'],
  [/^Event not found$/, 'Este encontro não existe mais.'],
  [/^Registration not found$/, 'Esta credencial não existe mais.'],
  [/^Name (is required|must)/, 'Escreva pelo menos três letras.'],
  [/^Email must/, 'Confira o e-mail.'],
  [/^Event date/, 'Escolha um dia que ainda não passou.'],
  [/^Location/, 'Diga onde vai ser.'],
  [/^Capacity must cover the (\d+)/, 'Já são $1 pessoas inscritas. As vagas não podem ser menos que isso.'],
  [/^Capacity/, 'Coloque pelo menos uma vaga.'],
  [/^(At least one category|Unknown category)/, 'Escolha pelo menos um tipo.'],
  [/^Description/, 'O texto pode ter até mil letras.'],
];

export function translate(message: string): string {
  const [pattern, text] = MESSAGES.find(([candidate]) => candidate.test(message)) ?? [];
  return pattern && text ? text.replace('$1', pattern.exec(message)?.[1] ?? '') : 'Não deu certo. Espere um pouco e tente de novo.';
}
