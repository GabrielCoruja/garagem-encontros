/*
  Carros de lado, com a frente para a direita. O chão fica em y = 230 e a roda tem raio 40.
  Cada carroceria é um conjunto de curvas, sem copiar o desenho de um modelo real.
*/
export type Kind = 'compact' | 'sedan' | 'coupe' | 'van' | 'round';

export interface Shape {
  /** Contorno de cima, da traseira à frente. A parte de baixo e os para-lamas são calculados. */
  top: string;
  start: number;
  glass: string[];
  seams: string;
  rear: number;
  front: number;
  tail: [x: number, y: number];
  lamp: [x: number, y: number];
}

export const SHAPES: Record<Kind, Shape> = {
  compact: {
    top: 'M66 186L62 132C62 112 70 102 80 94C92 66 108 48 134 42C180 34 300 34 336 44C370 56 396 82 420 106L530 118C560 122 576 134 580 158L582 186',
    start: 66, rear: 160, front: 470, tail: [63, 122], lamp: [566, 136],
    glass: ['M102 100C112 76 126 58 146 52C176 47 212 46 240 46V102Z', 'M252 46C290 46 318 48 330 53C352 64 372 84 388 104L252 102Z'],
    seams: 'M246 46V178H404C408 150 404 124 392 106M246 178C224 178 214 160 210 142',
  },
  sedan: {
    top: 'M34 186L30 150C28 128 34 119 52 115L128 107C150 82 176 52 206 45C236 37 330 37 360 45C392 54 420 82 446 107L560 119C590 123 606 135 610 158L612 186',
    start: 34, rear: 142, front: 494, tail: [32, 126], lamp: [595, 138],
    glass: ['M160 105C178 80 194 61 212 55C232 50 256 49 276 49V105Z', 'M288 49C318 49 340 51 352 55C374 65 396 85 414 105H288Z'],
    seams: 'M282 49V178H424C430 150 426 126 416 107M282 178H206C196 178 192 164 190 146M128 107L122 116L60 122',
  },
  coupe: {
    top: 'M24 186L20 148C20 128 28 120 46 114L96 104C134 79 176 55 214 48C248 42 300 43 326 51C352 61 378 85 398 107L576 119C606 123 620 137 624 158L626 186',
    start: 24, rear: 140, front: 508, tail: [22, 124], lamp: [609, 139],
    glass: ['M150 100C176 79 204 63 232 57V102Z', 'M244 55C280 51 306 53 318 59C338 71 354 87 368 104L244 102Z'],
    seams: 'M238 55V178H404C410 150 402 124 386 107M412 108L572 128',
  },
  van: {
    top: 'M44 186L40 70C40 40 56 26 84 24H500C536 24 552 34 564 60L596 128C602 142 604 152 604 166V186',
    start: 44, rear: 150, front: 492, tail: [42, 128], lamp: [589, 142],
    glass: ['M68 50H160V102H66Z', 'M174 50H284V102H174Z', 'M298 50H404V102H298Z', 'M418 50H506C520 50 526 55 532 65L551 102H418Z'],
    seams: 'M291 50V178M411 50V178M291 178H206M411 178H438',
  },
  round: {
    top: 'M62 186C56 140 84 112 120 104C150 62 196 34 262 30C330 26 372 44 404 84C412 94 420 102 430 106C500 108 574 124 582 168L584 186',
    start: 62, rear: 156, front: 478, tail: [70, 140], lamp: [566, 140],
    glass: ['M172 97C196 66 224 50 258 46V99Z', 'M270 46C316 42 346 54 368 76C378 86 384 92 388 99H270Z'],
    seams: 'M264 46V178H410C416 150 408 120 394 100M264 178H222',
  },
};

const ARCH = 47;

/** Fecha o contorno por baixo, com o recorte das duas rodas. */
export function outline({ top, start, rear, front }: Shape): string {
  const wheel = (x: number) => `H${x + ARCH}A${ARCH} ${ARCH} 0 0 0 ${x - ARCH} 186`;
  return `${top}${wheel(front)}${wheel(rear)}H${start}Z`;
}

const FLEET: Record<string, [Kind, string]> = {
  Corsa: ['compact', 'red'], Opala: ['coupe', 'gray'], Chevette: ['sedan', 'blue'], Monza: ['sedan', 'red'], Fusca: ['round', 'gray'],
  Brasilia: ['compact', 'blue'], Kombi: ['van', 'red'], Corcel: ['sedan', 'gray'], Maverick: ['coupe', 'blue'], Fiesta: ['compact', 'green'],
};

/** A mensagem da Locadora traz só o nome. A aparência de cada carro da frota já é conhecida aqui. */
export const looksOf = (carName: string): { kind: Kind; color: string } => {
  const [kind, color] = FLEET[carName] ?? ['sedan', 'gray'];
  return { kind, color };
};
