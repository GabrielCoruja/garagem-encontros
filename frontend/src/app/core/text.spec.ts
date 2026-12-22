import { withOpala, waiting } from '../testing';
import { countdown, daysUntil, describePass, fullDate, ledDay, placesText, theCar, translate } from './text';

describe('datas', () => {
  const now = '2026-12-22T23:30:00';

  it('escreve o dia do encontro sem escorregar de fuso', () => {
    expect(fullDate('2027-01-02T08:00:00')).toBe('sábado, 2 de janeiro, às 8h');
    expect(fullDate('2027-01-02T19:30:00')).toBe('sábado, 2 de janeiro, às 19h30');
    expect(ledDay('2027-01-02T08:00:00')).toBe('02 jan');
  });

  it('conta as noites que faltam, e não as horas', () => {
    expect(daysUntil('2026-12-23T00:10:00', now)).toBe(1);
    expect(countdown('2026-12-23T00:10:00', now)).toBe('é amanhã');
    expect(countdown('2026-12-22T23:50:00', now)).toBe('é hoje');
    expect(countdown('2026-12-22T20:00:00', now)).toBe('já aconteceu');
    expect(countdown('2027-01-02T08:00:00', now)).toBe('faltam 11 dias');
  });
});

describe('frases', () => {
  it('fala das vagas', () => {
    expect([placesText(40, 31), placesText(24, 23), placesText(10, 10)]).toEqual(['Restam 9 vagas de 40', 'Resta 1 vaga de 24', 'Lotado, 10 de 10']);
  });

  it('usa o artigo certo para cada carro', () => {
    expect([theCar('Kombi'), theCar('Brasilia'), theCar('Opala')]).toEqual(['a Kombi', 'a Brasília', 'o Opala']);
    expect(describePass(withOpala).title).toBe('Você vai com o Opala');
  });

  it('explica quem ficou sem carro', () => {
    const { text, tone } = describePass({ ...waiting, status: 'WITHOUT_CAR', reason: 'Nenhum cupê livre nessa data' });
    expect(text).toBe('Nenhum cupê livre nessa data. Dá para ir do mesmo jeito.');
    expect(tone).toBe('bad');
  });

  it('traduz os erros da API', () => {
    expect(translate('Capacity must cover the 31 people already registered')).toBe('Já são 31 pessoas inscritas. As vagas não podem ser menos que isso.');
    expect(translate('Event is full')).toBe('Este encontro acabou de lotar.');
    expect(translate('NullPointerException')).toBe('Não deu certo. Espere um pouco e tente de novo.');
  });
});
