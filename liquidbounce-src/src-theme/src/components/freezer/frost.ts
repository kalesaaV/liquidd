export type Crystal = [trunks: string, branches: string, twigs: string];

const BRANCH_ANGLE = Math.PI / 3;
const MAX_DEPTH = 2;

function seeded(seed: number): () => number {
    return () => {
        seed = (seed + 0x6d2b79f5) | 0;
        let value = Math.imul(seed ^ (seed >>> 15), 1 | seed);
        value = (value + Math.imul(value ^ (value >>> 7), 61 | value)) ^ value;
        return ((value ^ (value >>> 14)) >>> 0) / 4294967296;
    };
}

export function growCrystal(seed: number, reach: number, trunks: number): Crystal {
    const random = seeded(seed);
    const layers: string[][] = [[], [], []];

    function grow(x: number, y: number, angle: number, length: number, depth: number) {
        const endX = x + Math.cos(angle) * length;
        const endY = y + Math.sin(angle) * length;
        layers[depth].push(`M${x.toFixed(1)} ${y.toFixed(1)}L${endX.toFixed(1)} ${endY.toFixed(1)}`);
        if (depth === MAX_DEPTH || length < 16) {
            return;
        }

        const offshoots = Math.max(2, Math.floor(length / (depth === 0 ? 17 : 11)));
        for (let i = 1; i <= offshoots; i++) {
            const along = i / (offshoots + 1);
            const shrink = (1 - along * 0.78) * (depth === 0 ? 0.4 : 0.48);
            for (const side of [-1, 1]) {
                if (random() < 0.14) {
                    continue;
                }
                grow(
                    x + (endX - x) * along,
                    y + (endY - y) * along,
                    angle + side * BRANCH_ANGLE,
                    length * shrink * (0.65 + random() * 0.7),
                    depth + 1
                );
            }
        }
    }

    grow(0, 0, Math.PI / 4 + (random() - 0.5) * 0.3, reach * (0.7 + random() * 0.3), 0);

    for (let i = 1; i < trunks; i++) {
        const far = i / trunks;
        const root = reach * (0.1 + far * 0.75) * (0.85 + random() * 0.3);
        const length = reach * (0.52 - far * 0.34) * (0.75 + random() * 0.5);
        const lean = Math.PI / 2 - 0.25 - random() * 0.7;
        if (i % 2) {
            grow(root, 0, lean, length, 0);
        } else {
            grow(0, root, Math.PI / 2 - lean, length, 0);
        }
    }

    return layers.map(paths => paths.join("")) as Crystal;
}
