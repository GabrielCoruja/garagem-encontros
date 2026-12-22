/*
  O circuito da temporada. A pista é uma curva suave e fechada que passa por alguns pontos,
  e tudo nela é medido em fração de volta: 0 é a largada, 1 é a bandeirada.
*/
export type Point = readonly [x: number, y: number];
export interface Spot { x: number; y: number; /** Direção de quem anda, em graus */ angle: number; /** Para fora da pista */ nx: number; ny: number }

const STEPS = 40;
const round = (value: number) => Math.round(value * 10) / 10;

export class Track {
  /** Linha do meio, em curvas de Bézier. */
  readonly d: string;
  private readonly samples: Array<{ x: number; y: number; at: number }> = [];
  private readonly length: number;

  constructor(points: readonly Point[]) {
    const point = (i: number) => points[(i + points.length) % points.length];
    let d = `M${points[0].join(' ')}`;
    let length = 0;
    points.forEach((from, i) => {
      const [before, to, after] = [point(i - 1), point(i + 1), point(i + 2)];
      // Catmull-Rom: a pista chega em cada ponto apontando para o seguinte
      const c1: Point = [from[0] + (to[0] - before[0]) / 6, from[1] + (to[1] - before[1]) / 6];
      const c2: Point = [to[0] - (after[0] - from[0]) / 6, to[1] - (after[1] - from[1]) / 6];
      d += `C${[...c1, ...c2, ...to].map(round).join(' ')}`;
      for (let step = i === 0 ? 0 : 1; step <= STEPS; step += 1) {
        const t = step / STEPS;
        const [a, b, c, e] = [(1 - t) ** 3, 3 * (1 - t) ** 2 * t, 3 * (1 - t) * t ** 2, t ** 3];
        const x = a * from[0] + b * c1[0] + c * c2[0] + e * to[0];
        const y = a * from[1] + b * c1[1] + c * c2[1] + e * to[1];
        const last = this.samples.at(-1);
        if (last) length += Math.hypot(x - last.x, y - last.y);
        this.samples.push({ x, y, at: length });
      }
    });
    this.d = `${d}Z`;
    this.length = length;
  }

  /** Onde fica uma fração da volta. Passar de 1 é começar outra volta. */
  at(t: number): Spot {
    const target = (((t % 1) + 1) % 1) * this.length;
    let [low, high] = [0, this.samples.length - 1];
    while (high - low > 1) {
      const middle = (low + high) >> 1;
      if (this.samples[middle].at <= target) low = middle; else high = middle;
    }
    const [a, b] = [this.samples[low], this.samples[high]];
    const part = b.at === a.at ? 0 : (target - a.at) / (b.at - a.at);
    const [before, after] = [this.samples[Math.max(0, low - 2)], this.samples[Math.min(this.samples.length - 1, high + 2)]];
    const [dx, dy] = [after.x - before.x, after.y - before.y];
    const size = Math.hypot(dx, dy) || 1;
    return { x: a.x + (b.x - a.x) * part, y: a.y + (b.y - a.y) * part, angle: (Math.atan2(dy, dx) * 180) / Math.PI, nx: dy / size, ny: -dx / size };
  }

  /** Linha paralela à pista. Distância positiva é para fora. */
  edge(distance: number, from = 0, to = 1): string {
    const count = Math.max(2, Math.round((to - from) * 260));
    const line = Array.from({ length: count + 1 }, (_, i) => {
      const { x, y, nx, ny } = this.at(Math.min(from + ((to - from) * i) / count, 0.99999));
      return `${round(x + nx * distance)} ${round(y + ny * distance)}`;
    }).join('L');
    return `M${line}${from === 0 && to === 1 ? 'Z' : ''}`;
  }

  /** Trechos de curva fechada, onde vai a zebra. `side` diz para que lado a pista dobra. */
  corners(minTurn = 6): Array<{ from: number; to: number; side: 1 | -1 }> {
    const count = 160;
    const found: Array<{ from: number; to: number; side: 1 | -1 }> = [];
    for (let i = 0; i < count; i += 1) {
      const turn = ((this.at((i + 1) / count).angle - this.at(i / count).angle + 540) % 360) - 180;
      if (Math.abs(turn) < minTurn) continue;
      const side = turn > 0 ? -1 : 1; // a zebra fica por dentro da curva
      const last = found.at(-1);
      if (last && last.side === side && i / count - last.to <= 1.5 / count) last.to = (i + 1) / count;
      else found.push({ from: i / count, to: (i + 1) / count, side });
    }
    return found.filter(({ from, to }) => to - from >= 4 / count);
  }
}

/** Quantos dias cabem em uma volta: três meses, ou até o último encontro com uma folga. */
export const lapDays = (days: readonly number[]) => Math.max(90, ...days.map((day) => day + 6));

/** Dias até cada encontro viram frações de volta, em ordem e sem um em cima do outro. */
export function place(days: readonly number[], gap: number, first = 0.05, last = 0.95): number[] {
  const lap = lapDays(days);
  const room = Math.min(gap, days.length > 1 ? (last - first) / (days.length - 1) : gap);
  const spots = days.map((day) => first + (Math.max(0, day) / lap) * (last - first));
  for (let i = 1; i < spots.length; i += 1) spots[i] = Math.max(spots[i], spots[i - 1] + room);
  // Se a fila passou do fim, empurra de volta.
  for (let i = spots.length - 1; i >= 0; i -= 1) spots[i] = Math.min(spots[i], last - (spots.length - 1 - i) * room);
  return spots;
}
