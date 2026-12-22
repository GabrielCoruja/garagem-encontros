import { place, Track } from './geometry';

const square = new Track([[0, 100], [0, 0], [100, 0], [100, 100]]);

describe('pista', () => {
  it('começa e termina no mesmo lugar', () => {
    expect(square.at(0)).toMatchObject({ x: 0, y: 100 });
    expect(square.at(1)).toMatchObject(square.at(0));
    expect(square.at(0.99999).x).toBeCloseTo(0, 0);
  });

  it('mede a volta por distância: metade da volta é o canto oposto', () => {
    const half = square.at(0.5);
    expect(half.x).toBeCloseTo(100, 0);
    expect(half.y).toBeCloseTo(0, 0);
  });

  it('sabe o que é fora da pista', () => {
    for (const t of [0.1, 0.35, 0.6, 0.85]) {
      const { x, y, nx, ny } = square.at(t);
      const away = (px: number, py: number) => Math.hypot(px - 50, py - 50);
      expect(away(x + nx * 10, y + ny * 10)).toBeGreaterThan(away(x, y));
    }
  });
});

describe('lugar de cada encontro', () => {
  it('segue a distância em dias', () => {
    const [near, far] = place([10, 80], 0.05);
    expect(near).toBeLessThan(0.2);
    expect(far).toBeGreaterThan(0.8);
  });

  it('separa os que caem no mesmo dia', () => {
    const spots = place([20, 20, 21], 0.06);
    expect(spots[1] - spots[0]).toBeCloseTo(0.06);
    expect(spots[2] - spots[1]).toBeCloseTo(0.06);
  });

  it('cabe muita gente sem passar do fim', () => {
    const spots = place(Array.from({ length: 40 }, () => 85), 0.06);
    expect(Math.min(...spots)).toBeGreaterThanOrEqual(0.04);
    expect(Math.max(...spots)).toBeLessThanOrEqual(0.95 + 1e-9);
    expect([...spots].sort((a, b) => a - b)).toEqual(spots);
  });
});
