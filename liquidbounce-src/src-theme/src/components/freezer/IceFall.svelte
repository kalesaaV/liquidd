<script lang="ts">
    import {onMount} from "svelte";

    interface Flake {
        x: number;
        y: number;
        size: number;
        speed: number;
        sway: number;
        phase: number;
        spin: number;
        alpha: number;
        crystal: boolean;
    }

    let {count = 46, vapor = true}: {
        count?: number;
        vapor?: boolean;
    } = $props();

    const FRAME_MILLIS = 1000 / 30;
    const MAX_FRAME_MILLIS = 100;

    let canvas: HTMLCanvasElement;

    function createFlake(): Flake {
        const depth = Math.random();
        return {
            x: Math.random(),
            y: Math.random(),
            size: 1.4 + depth * 5,
            speed: 0.018 + depth * 0.04,
            sway: 0.004 + Math.random() * 0.012,
            phase: Math.random() * Math.PI * 2,
            spin: (Math.random() - 0.5) * 0.9,
            alpha: 0.22 + depth * 0.5,
            crystal: depth > 0.5
        };
    }

    function drawFlake(context: CanvasRenderingContext2D, flake: Flake, seconds: number) {
        const x = (flake.x + Math.sin(seconds * 0.6 + flake.phase) * flake.sway) * canvas.width;
        const y = (flake.y * 1.1 - 0.05) * canvas.height;
        const size = flake.size * canvas.height / 1080;

        context.globalAlpha = flake.alpha;
        context.beginPath();
        if (!flake.crystal) {
            context.arc(x, y, size, 0, Math.PI * 2);
            context.fill();
            return;
        }

        const angle = flake.phase + seconds * flake.spin;
        for (let arm = 0; arm < 3; arm++) {
            const armX = Math.cos(angle + arm * Math.PI / 3) * size * 1.7;
            const armY = Math.sin(angle + arm * Math.PI / 3) * size * 1.7;
            context.moveTo(x - armX, y - armY);
            context.lineTo(x + armX, y + armY);
        }
        context.stroke();
    }

    onMount(() => {
        const context = canvas.getContext("2d");
        if (!context) {
            return;
        }

        const flakes = Array.from({length: count}, createFlake);
        const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        const color = getComputedStyle(canvas).color;
        let lastFrame = performance.now();
        let request = 0;

        function draw(now: number) {
            context!.clearRect(0, 0, canvas.width, canvas.height);
            context!.fillStyle = color;
            context!.strokeStyle = color;
            context!.lineWidth = Math.max(1, canvas.height / 900);
            flakes.forEach(flake => drawFlake(context!, flake, now / 1000));
        }

        function frame(now: number) {
            request = requestAnimationFrame(frame);
            const elapsed = now - lastFrame;
            if (elapsed < FRAME_MILLIS) {
                return;
            }
            lastFrame = now;

            const seconds = Math.min(elapsed, MAX_FRAME_MILLIS) / 1000;
            for (const flake of flakes) {
                flake.y = (flake.y + flake.speed * seconds) % 1;
            }
            draw(now);
        }

        function resize() {
            canvas.width = canvas.offsetWidth;
            canvas.height = canvas.offsetHeight;
            draw(lastFrame);
        }

        const observer = new ResizeObserver(resize);
        observer.observe(canvas);
        if (!reducedMotion) {
            request = requestAnimationFrame(frame);
        }

        return () => {
            observer.disconnect();
            cancelAnimationFrame(request);
        };
    });
</script>

<div class="icefall" aria-hidden="true">
    {#if vapor}
        <div class="vapor"></div>
        <div class="vapor slow"></div>
    {/if}
    <canvas bind:this={canvas}></canvas>
</div>

<style lang="scss">
  .icefall {
    position: absolute;
    inset: 0;
    overflow: hidden;
    pointer-events: none;
  }

  canvas {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    color: var(--frost-line-color);
  }

  .vapor {
    position: absolute;
    left: -30%;
    right: -30%;
    bottom: -14%;
    height: 46%;
    background-image: radial-gradient(ellipse 26% 60% at 18% 76%, var(--frost-vapor-color), transparent),
    radial-gradient(ellipse 32% 52% at 47% 84%, var(--frost-vapor-color), transparent),
    radial-gradient(ellipse 28% 66% at 78% 78%, var(--frost-vapor-color), transparent);
    animation: drift 17s ease-in-out infinite alternate;

    &.slow {
      transform: scaleX(-1);
      animation-duration: 29s;
      animation-name: drift-back;
    }
  }

  @keyframes drift {
    from {
      transform: translate(-7%, 5%);
    }
    to {
      transform: translate(8%, -5%);
    }
  }

  @keyframes drift-back {
    from {
      transform: scaleX(-1) translate(-9%, 0);
    }
    to {
      transform: scaleX(-1) translate(6%, 8%);
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .vapor {
      animation: none;
    }
  }
</style>
