<script>
    import { freezing, resting } from "../../freezer.js";

    const random = (min, max) => min + Math.random() * (max - min);

    // Sparse ice dust that settles through the still air of the chamber.
    const dust = Array.from({ length: 22 }, (_, index) => {
        const duration = random(16, 34);
        return {
            left: random(0, 100),
            size: random(2, 5.5),
            sway: random(-70, 70),
            spin: random(-220, 220),
            opacity: random(0.25, 0.7),
            duration,
            delay: -random(0, duration),
            shard: index % 3 === 0,
        };
    });

    // Plumes of liquid nitrogen vapor that creep along the floor.
    const plumes = Array.from({ length: 7 }, (_, index) => {
        const duration = random(13, 24);
        return {
            left: -18 + index * 17 + random(-5, 5),
            width: random(360, 560),
            height: random(120, 190),
            opacity: random(0.45, 0.8),
            duration,
            delay: -random(0, duration),
            reverse: index % 2 === 1,
        };
    });

    // Jets that rise while the chamber is flooded for a shock freeze.
    const jets = Array.from({ length: 6 }, (_, index) => {
        const duration = random(5, 8);
        return {
            left: 4 + index * 17 + random(-4, 4),
            width: random(260, 380),
            duration,
            delay: -random(0, duration),
        };
    });
</script>

<div class="backdrop" class:freezing={$freezing} class:resting={$resting} aria-hidden="true">
    <div class="dust">
        {#each dust as particle}
            <span
                class="particle"
                class:shard={particle.shard}
                style:left="{particle.left}%"
                style:width="{particle.size}px"
                style:height="{particle.size}px"
                style:--sway="{particle.sway}px"
                style:--spin="{particle.spin}deg"
                style:--opacity={particle.opacity}
                style:animation-duration="{particle.duration}s"
                style:animation-delay="{particle.delay}s"
            ></span>
        {/each}
    </div>

    <div class="vapor">
        {#each plumes as plume}
            <span
                class="plume"
                class:reverse={plume.reverse}
                style:left="{plume.left}%"
                style:width="{plume.width}px"
                style:height="{plume.height}px"
                style:--opacity={plume.opacity}
                style:animation-duration="{plume.duration}s"
                style:animation-delay="{plume.delay}s"
            ></span>
        {/each}
    </div>

    <div class="surge">
        {#each jets as jet}
            <span
                class="jet"
                style:left="{jet.left}%"
                style:width="{jet.width}px"
                style:animation-duration="{jet.duration}s"
                style:animation-delay="{jet.delay}s"
            ></span>
        {/each}
    </div>
</div>

<style>
    .backdrop {
        position: fixed;
        inset: 0;
        z-index: -1;
        overflow: hidden;
        pointer-events: none;
    }

    .dust {
        position: absolute;
        inset: 0;
        opacity: 0.75;
        transition: opacity 2s ease;
    }

    .freezing .dust {
        opacity: 1;
    }

    .particle {
        position: absolute;
        top: -12px;
        border-radius: 50%;
        background: radial-gradient(circle, var(--ice-white) 0%, rgba(125, 211, 252, 0.55) 60%, transparent 100%);
        box-shadow: 0 0 6px rgba(165, 243, 252, 0.7);
        opacity: 0;
        will-change: transform, opacity;
        animation: settle linear infinite;
    }

    /* A splinter of ice among the dust. */
    .particle.shard {
        border-radius: 0;
        background: linear-gradient(135deg, var(--ice-white), rgba(0, 229, 255, 0.5));
        clip-path: polygon(50% 0, 100% 50%, 50% 100%, 0 50%);
        box-shadow: none;
    }

    @keyframes settle {
        0% {
            transform: translate3d(0, 0, 0) rotate(0deg);
            opacity: 0;
        }
        8%, 88% {
            opacity: var(--opacity);
        }
        50% {
            transform: translate3d(var(--sway), 52vh, 0) rotate(calc(var(--spin) / 2));
        }
        100% {
            transform: translate3d(calc(var(--sway) * -0.4), 104vh, 0) rotate(var(--spin));
            opacity: 0;
        }
    }

    .vapor,
    .surge {
        position: absolute;
        left: 0;
        right: 0;
        bottom: 0;
        transform-origin: bottom;
    }

    .vapor {
        height: 200px;
        opacity: 0.55;
        transition: opacity 2s ease, transform 2.5s ease;
    }

    .freezing .vapor {
        opacity: 1;
        transform: scaleY(1.45);
    }

    .plume {
        position: absolute;
        bottom: -70px;
        background: radial-gradient(
            ellipse at center,
            rgba(240, 249, 255, 0.3) 0%,
            rgba(165, 243, 252, 0.16) 35%,
            rgba(125, 211, 252, 0.05) 60%,
            transparent 72%
        );
        opacity: var(--opacity);
        will-change: transform;
        animation: creep ease-in-out infinite alternate;
    }

    .plume.reverse {
        animation-direction: alternate-reverse;
    }

    @keyframes creep {
        from {
            transform: translate3d(-90px, 10px, 0) scale(1, 0.9);
        }
        to {
            transform: translate3d(90px, -14px, 0) scale(1.18, 1.12);
        }
    }

    /* Hidden once it has faded out, so the jets cost nothing while the chamber only holds its temperature. */
    .surge {
        height: 70vh;
        opacity: 0;
        visibility: hidden;
        transition: opacity 2.5s ease, visibility 0s 2.5s;
    }

    .freezing .surge {
        opacity: 1;
        visibility: visible;
        transition: opacity 2.5s ease, visibility 0s;
    }

    .jet {
        position: absolute;
        bottom: -160px;
        height: 320px;
        background: radial-gradient(
            ellipse at center,
            rgba(240, 249, 255, 0.22) 0%,
            rgba(0, 229, 255, 0.1) 40%,
            transparent 70%
        );
        opacity: 0;
        animation: rise ease-out infinite paused;
    }

    .freezing .jet {
        will-change: transform, opacity;
        animation-play-state: running;
    }

    @keyframes rise {
        0% {
            transform: translate3d(0, 40px, 0) scale(0.7, 0.6);
            opacity: 0;
        }
        25% {
            opacity: 1;
        }
        100% {
            transform: translate3d(30px, -46vh, 0) scale(1.5, 1.3);
            opacity: 0;
        }
    }

    .resting .particle,
    .resting .plume {
        animation-play-state: paused;
    }

    @media (prefers-reduced-motion: reduce) {
        .particle,
        .plume,
        .jet {
            animation: none;
        }
    }
</style>
