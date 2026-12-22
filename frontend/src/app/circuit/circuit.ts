import { afterRenderEffect, Component, computed, DestroyRef, type ElementRef, inject, input, signal, viewChild } from '@angular/core';
import { Meets } from '../core/meets';
import type { Meet } from '../core/models';
import { countdown, daysUntil, fullDate, ledDay } from '../core/text';
import { CarTop } from './car-top';
import { place, type Point, Track } from './geometry';

interface Layout { width: number; height: number; road: number; gap: number; car: number; track: Track }

const layout = (width: number, height: number, road: number, gap: number, car: number, points: Point[]): Layout =>
  ({ width, height, road, gap, car, track: new Track(points) });

/** Tela larga: o cartaz cabe no miolo do circuito. */
const WIDE = layout(1440, 730, 62, 0.062, 0.52, [
  [186, 460], [196, 282], [330, 148], [500, 180], [668, 124], [850, 162], [1030, 112], [1198, 156], [1258, 296],
  [1206, 412], [1256, 528], [1130, 626], [930, 586], [720, 634], [510, 590], [318, 630], [208, 580],
]);
/** Celular e tablet: circuito menor, só com as datas, e o cartaz embaixo ou ao lado. */
const COMPACT = layout(400, 388, 27, 0.09, 0.25, [
  [80, 270], [76, 166], [126, 94], [202, 110], [270, 80], [328, 124], [314, 204], [328, 282], [266, 332], [196, 312], [124, 334],
]);

/** A temporada desenhada como uma volta: a distância entre as curvas é a distância entre os dias. */
@Component({
  selector: 'app-circuit',
  imports: [CarTop],
  templateUrl: './circuit.html',
  styleUrl: './circuit.css',
})
export class Circuit {
  protected readonly meets = inject(Meets);
  protected readonly text = { countdown, daysUntil, fullDate, ledDay };

  /** Tipo de encontro em destaque, ou nulo para todos. */
  readonly highlight = input<number | null>(null);

  private readonly wide = signal(true);
  protected readonly layout = computed(() => (this.wide() ? WIDE : COMPACT));

  protected readonly road = computed(() => {
    const { track, road } = this.layout();
    const edge = road / 2;
    return {
      d: track.d,
      edges: [track.edge(edge + road * 0.07), track.edge(-edge - road * 0.07)],
      curbs: track.corners().map(({ from, to, side }) => track.edge(side * -1 * (edge - road * 0.09), from, to)),
      start: `translate(${track.at(0).x} ${track.at(0).y}) rotate(${track.at(0).angle})`,
    };
  });

  protected readonly gates = computed(() => {
    const { track, width, height, gap } = this.layout();
    const season = this.meets.season();
    const spots = place(season.map((meet) => daysUntil(meet.eventDate)), gap);
    return season.map((meet, i) => {
      const { x, y, nx, ny } = track.at(spots[i]);
      return { meet, at: spots[i], left: (x / width) * 100, top: (y / height) * 100, nx, ny };
    });
  });

  protected readonly selectedId = computed(() => this.meets.selected()?.id);
  protected readonly target = computed(() => this.gates().find(({ meet }) => meet.id === this.selectedId())?.at ?? 0);
  protected readonly matches = (meet: Meet) => this.highlight() === null || meet.categories.some(({ id }) => id === this.highlight());

  private readonly car = viewChild.required<ElementRef<SVGGElement>>('car');
  private readonly covered = viewChild.required<ElementRef<SVGPathElement>>('covered');
  private position = 0;

  constructor() {
    const query = window.matchMedia('(min-width: 1280px)');
    const follow = () => this.wide.set(query.matches);
    follow();
    query.addEventListener('change', follow);
    inject(DestroyRef).onDestroy(() => query.removeEventListener('change', follow));

    // O carro anda sempre para a frente, como o tempo. Voltar para um encontro anterior é dar outra volta.
    afterRenderEffect(() => {
      const [track, target] = [this.layout().track, this.target()];
      const from = this.position;
      this.position = target;
      this.drive(track, from, target);
    });
  }

  private drive(track: Track, from: number, to: number): void {
    const distance = to >= from ? to - from : 1 - from + to;
    const steps = Math.max(2, Math.ceil(distance * 90));
    let last = track.at(from).angle;
    const frames = Array.from({ length: steps + 1 }, (_, i) => {
      const t = from + (distance * i) / steps;
      const { x, y, angle } = track.at(t);
      // O giro é somado aos poucos, para o carro não rodar ao passar de 180 para -180 graus
      last += ((angle - last + 540) % 360) - 180;
      return { transform: `translate(${x}px, ${y}px) rotate(${last + 90}deg)`, strokeDasharray: `${t % 1 || (t > 0 ? 1 : 0)} 2` };
    });
    const [car, covered] = [this.car().nativeElement, this.covered().nativeElement];
    const end = frames[steps];
    car.style.transform = end.transform;
    covered.style.strokeDasharray = end.strokeDasharray;
    if (distance < 0.002 || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    const timing = { duration: Math.min(2_400, 500 + distance * 3_000), easing: 'cubic-bezier(.5, .05, .25, 1)' };
    car.animate(frames.map(({ transform }) => ({ transform })), timing);
    covered.animate(frames.map(({ strokeDasharray }) => ({ strokeDasharray })), timing);
  }
}
