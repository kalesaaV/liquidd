<script>
    import { freezing } from "../../freezer.js";

    const CORNERS = ["top-left", "top-right", "bottom-right", "bottom-left"];
    const SIZE = 340;
    const DEEP_SIZE = 460;

    // Seeded, so the frost keeps its shape from one start of the launcher to the next.
    function seeded(seed) {
        return () => {
            seed = (seed + 0x6d2b79f5) | 0;
            let value = Math.imul(seed ^ (seed >>> 15), 1 | seed);
            value = (value + Math.imul(value ^ (value >>> 7), 61 | value)) ^ value;
            return ((value ^ (value >>> 14)) >>> 0) / 4294967296;
        };
    }

    /**
     * Ice dendrites that creep out of a corner at (0, 0) and along the two edges that meet there.
     * Ice branches at 60°, which is what makes it read as frost and not as a web.
     * Returns one path per depth: trunks, branches, twigs.
     */
    function crystal(seed, reach, trunks) {
        const random = seeded(seed);
        const layers = [[], [], []];

        const grow = (x, y, angle, length, depth) => {
            const endX = x + Math.cos(angle) * length;
            const endY = y + Math.sin(angle) * length;
            layers[depth].push(`M${x.toFixed(1)} ${y.toFixed(1)}L${endX.toFixed(1)} ${endY.toFixed(1)}`);
            if (depth === 2 || length < 16) return;

            const offshoots = Math.max(2, Math.floor(length / (depth === 0 ? 17 : 11)));
            for (let i = 1; i <= offshoots; i++) {
                const along = i / (offshoots + 1);
                const shrink = (1 - along * 0.78) * (depth === 0 ? 0.4 : 0.48);
                for (const side of [-1, 1]) {
                    if (random() < 0.14) continue;
                    grow(
                        x + (endX - x) * along,
                        y + (endY - y) * along,
                        angle + side * Math.PI / 3,
                        length * shrink * (0.65 + random() * 0.7),
                        depth + 1
                    );
                }
            }
        };

        // The longest fern grows out of the corner itself.
        grow(0, 0, Math.PI / 4 + (random() - 0.5) * 0.3, reach * (0.7 + random() * 0.3), 0);

        // The others take root along the frame, shorter the further they are from the corner.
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
        return layers.map(paths => paths.join(""));
    }

    const frost = CORNERS.map((corner, index) => ({
        corner,
        rime: crystal(11 + index * 7, SIZE * 0.78, 7),
        deep: crystal(101 + index * 13, DEEP_SIZE * 0.82, 7),
    }));

    // Rime on the glass: soft patches of frost with a grain of fine crystals over them.
    const texture = `url("data:image/svg+xml,${encodeURIComponent(`
        <svg xmlns="http://www.w3.org/2000/svg" width="480" height="480">
            <filter id="patches" x="0" y="0" width="100%" height="100%">
                <feTurbulence type="fractalNoise" baseFrequency="0.018 0.03" numOctaves="5" seed="7" stitchTiles="stitch"/>
                <feColorMatrix values="0 0 0 0 0.9  0 0 0 0 0.96  0 0 0 0 1  2.8 0 0 0 -1.1"/>
            </filter>
            <filter id="grain" x="0" y="0" width="100%" height="100%">
                <feTurbulence type="fractalNoise" baseFrequency="0.85" numOctaves="2" seed="3" stitchTiles="stitch"/>
                <feColorMatrix values="0 0 0 0 1  0 0 0 0 1  0 0 0 0 1  5 0 0 0 -2.9"/>
            </filter>
            <rect width="100%" height="100%" filter="url(#patches)" opacity="0.55"/>
            <rect width="100%" height="100%" filter="url(#grain)" opacity="0.6"/>
        </svg>
    `.replace(/\s+/g, " "))}")`;
</script>

<div class="overlay" class:freezing={$freezing} aria-hidden="true">
    <div class="rim"></div>
    <div class="rime light" style:background-image={texture}></div>
    <div class="rime heavy" style:background-image={texture}></div>

    {#each frost as { corner, rime, deep }}
        <svg class="crystal {corner}" width={SIZE} height={SIZE} viewBox="0 0 {SIZE} {SIZE}">
            <path class="trunk" d={rime[0]} />
            <path class="branch" d={rime[1]} />
            <path class="twig" d={rime[2]} />
        </svg>
        <svg class="crystal deep {corner}" width={DEEP_SIZE} height={DEEP_SIZE} viewBox="0 0 {DEEP_SIZE} {DEEP_SIZE}">
            <path class="trunk" d={deep[0]} pathLength="1" />
            <path class="branch" d={deep[1]} pathLength="1" />
            <path class="twig" d={deep[2]} pathLength="1" />
        </svg>
    {/each}
</div>

<style>
    .overlay {
        position: fixed;
        inset: 0;
        z-index: 1002;
        overflow: hidden;
        border-radius: inherit;
        pointer-events: none;
    }

    .rim {
        position: absolute;
        inset: 0;
        box-shadow:
            inset 0 0 90px rgba(125, 211, 252, 0.1),
            inset 0 0 22px rgba(240, 249, 255, 0.1);
        transition: box-shadow 2.5s ease;
    }

    .freezing .rim {
        box-shadow:
            inset 0 0 170px rgba(125, 211, 252, 0.24),
            inset 0 0 46px rgba(240, 249, 255, 0.26);
    }

    .rime {
        position: absolute;
        inset: 0;
        background-size: 480px 480px;
    }

    .rime.light {
        opacity: 0.6;
        -webkit-mask-image: radial-gradient(ellipse 74% 70% at center, transparent 62%, rgba(0, 0, 0, 0.45) 82%, black 100%);
        mask-image: radial-gradient(ellipse 74% 70% at center, transparent 62%, rgba(0, 0, 0, 0.45) 82%, black 100%);
    }

    /* The frost that creeps inwards during a shock freeze. */
    .rime.heavy {
        opacity: 0;
        -webkit-mask-image: radial-gradient(ellipse 70% 66% at center, transparent 42%, rgba(0, 0, 0, 0.5) 70%, black 100%);
        mask-image: radial-gradient(ellipse 70% 66% at center, transparent 42%, rgba(0, 0, 0, 0.5) 70%, black 100%);
        transition: opacity 3s ease;
    }

    .freezing .rime.heavy {
        opacity: 0.9;
    }

    .crystal {
        position: absolute;
        top: 0;
        left: 0;
        overflow: hidden;
        fill: none;
        stroke: var(--ice-white);
        stroke-linecap: round;
        opacity: 0.5;
        transform-origin: 0 0;
        -webkit-mask-image: radial-gradient(circle at 0 0, black 0%, rgba(0, 0, 0, 0.7) 38%, transparent 72%);
        mask-image: radial-gradient(circle at 0 0, black 0%, rgba(0, 0, 0, 0.7) 38%, transparent 72%);
        transition: opacity 2.5s ease, transform 3s ease;
    }

    /* Every corner is the top left one, mirrored into place around its own corner of the window. */
    .crystal.top-left {
        --mirror: scale(1, 1);
    }

    .crystal.top-right {
        left: 100%;
        --mirror: scale(-1, 1);
    }

    .crystal.bottom-right {
        top: 100%;
        left: 100%;
        --mirror: scale(-1, -1);
    }

    .crystal.bottom-left {
        top: 100%;
        --mirror: scale(1, -1);
    }

    .crystal {
        transform: var(--mirror) scale(0.8);
    }

    .freezing .crystal {
        opacity: 0.85;
        transform: var(--mirror) scale(1.06);
    }

    .trunk {
        stroke-width: 1.5;
        stroke-opacity: 0.85;
    }

    .branch {
        stroke-width: 1;
        stroke-opacity: 0.7;
    }

    .twig {
        stroke-width: 0.7;
        stroke-opacity: 0.55;
    }

    /* Drawn stroke by stroke once the freeze starts; resets after it has faded out again. */
    .crystal.deep {
        opacity: 0;
        transform: var(--mirror);
        stroke: var(--ice-blue);
        -webkit-mask-image: radial-gradient(circle at 0 0, black 0%, rgba(0, 0, 0, 0.5) 34%, transparent 66%);
        mask-image: radial-gradient(circle at 0 0, black 0%, rgba(0, 0, 0, 0.5) 34%, transparent 66%);
        transition: opacity 3s ease;
    }

    .freezing .crystal.deep {
        opacity: 0.55;
        transform: var(--mirror);
        transition: opacity 0.8s ease;
    }

    .deep path {
        stroke-dasharray: 1;
        stroke-dashoffset: 1;
        transition: stroke-dashoffset 0s linear 3s;
    }

    .freezing .deep .trunk {
        stroke-dashoffset: 0;
        transition: stroke-dashoffset 2s ease-out;
    }

    .freezing .deep .branch {
        stroke-dashoffset: 0;
        transition: stroke-dashoffset 3.4s ease-out 0.7s;
    }

    .freezing .deep .twig {
        stroke-dashoffset: 0;
        transition: stroke-dashoffset 5s ease-out 1.6s;
    }

    @media (prefers-reduced-motion: reduce) {
        .rim,
        .rime,
        .crystal,
        .deep path {
            transition-duration: 0s !important;
            transition-delay: 0s !important;
        }
    }
</style>
