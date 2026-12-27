<script lang="ts">
    import {growCrystal} from "./frost";

    const SIZE = 400;
    const CORNERS = ["top-left", "top-right", "bottom-right", "bottom-left"];
    const crystals = CORNERS.map((corner, index) => ({
        corner,
        paths: growCrystal(11 + index * 7, SIZE * 0.86, 8)
    }));
</script>

<div class="frost" aria-hidden="true">
    <div class="rime"></div>
    {#each crystals as {corner, paths} (corner)}
        <svg class="crystal {corner}" viewBox="0 0 {SIZE} {SIZE}">
            <path class="trunk" d={paths[0]}/>
            <path class="branch" d={paths[1]}/>
            <path class="twig" d={paths[2]}/>
        </svg>
    {/each}
</div>

<style lang="scss">
  .frost {
    position: absolute;
    inset: 0;
    overflow: hidden;
    pointer-events: none;
    box-shadow: inset 0 0 140px var(--frost-rim-color), inset 0 0 26px var(--frost-rim-edge-color);
    animation: settle 900ms ease-out both;
  }

  .rime {
    position: absolute;
    inset: 0;
    opacity: 0.7;
    background-image: url("/img/freezer/rime.png");
    mask-image: radial-gradient(ellipse 72% 68% at center, transparent 62%, rgba(0, 0, 0, 0.4) 84%, black 100%);
  }

  .crystal {
    --mirror: scale(1, 1);

    position: absolute;
    top: 0;
    left: 0;
    width: min(38vh, 26vw);
    height: min(38vh, 26vw);
    overflow: hidden;
    fill: none;
    stroke: var(--frost-line-color);
    stroke-linecap: round;
    opacity: 0.6;
    transform: var(--mirror);
    transform-origin: 0 0;
    mask-image: radial-gradient(circle at 0 0, black 0%, rgba(0, 0, 0, 0.7) 40%, transparent 78%);
    animation: grow 1100ms cubic-bezier(0.16, 1, 0.3, 1) both;

    &.top-right {
      --mirror: scale(-1, 1);
      left: 100%;
    }

    &.bottom-right {
      --mirror: scale(-1, -1);
      top: 100%;
      left: 100%;
    }

    &.bottom-left {
      --mirror: scale(1, -1);
      top: 100%;
    }
  }

  .trunk {
    stroke-width: 1.8;
    stroke-opacity: 0.85;
  }

  .branch {
    stroke-width: 1.2;
    stroke-opacity: 0.7;
  }

  .twig {
    stroke-width: 0.8;
    stroke-opacity: 0.55;
  }

  @keyframes settle {
    from {
      opacity: 0;
    }
  }

  @keyframes grow {
    from {
      transform: var(--mirror) scale(0.45);
      opacity: 0;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .frost,
    .crystal {
      animation: none;
    }
  }
</style>
