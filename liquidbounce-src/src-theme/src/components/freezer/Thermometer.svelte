<script lang="ts">
    import {coldness, temperature} from "./temperature";

    const cold = $derived(coldness($temperature));
</script>

<div class="thermometer" style="--cold: {cold}">
    <svg viewBox="0 0 10 20">
        <path class="glass" d="M3 3.5a2 2 0 0 1 4 0v8.2a3.6 3.6 0 1 1-4 0z"/>
        <circle class="nitrogen" cx="5" cy="14.6" r="2.1"/>
        <path class="nitrogen column" d="M5 14.6V{11.5 - (1 - cold) * 7}"/>
    </svg>
    <span class="value">{$temperature.toFixed(1)}°C</span>
</div>

<style lang="scss">
  .thermometer {
    display: flex;
    align-items: center;
    gap: 5px;
    color: color-mix(in srgb, var(--accent-soft-color), var(--accent-color) calc(var(--cold) * 100%));
  }

  svg {
    width: 9px;
    height: 18px;
  }

  .glass {
    fill: var(--glass-inset-color);
    stroke: currentColor;
    stroke-width: 1;
  }

  .nitrogen {
    fill: currentColor;
  }

  .column {
    stroke: currentColor;
    stroke-width: 1.6;
    stroke-linecap: round;
  }

  .value {
    font-variant-numeric: tabular-nums;
    white-space: nowrap;
    text-shadow: 0 0 calc(var(--cold) * 8px) var(--cryo-glow-color);
  }
</style>
