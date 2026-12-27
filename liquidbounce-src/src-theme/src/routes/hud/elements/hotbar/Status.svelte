<script lang="ts">
    export let max: number;
    export let value: number;
    export let color: string;
    export let alignRight: boolean;
    export let label: string | null = null;
    export let icon: string | null = null;
</script>

<div class="progress" class:align-right={alignRight}>
    {#if label}
        <div class="label">{label}</div>
    {/if}
    {#if icon}
        <img class="icon" src="img/hud/hotbar/icon-{icon}.svg" alt={icon}>
    {/if}
    <div
            class:align-right={alignRight}
            class="progress-bar"
            style="width: {Math.floor(
            (value / max) * 100,
        )}%; --fluid-color: {color};"
    ></div>
</div>

<style lang="scss">
  @use "../../../../freezer" as *;

  .label {
    color: var(--hotbar-text-color);
    position: absolute;
    z-index: 1;
    font-size: 14px;
    right: 8px;
    top: 50%;
    transform: translateY(-50%);
  }

  .icon {
    position: absolute;
    z-index: 1;
    left: 7px;
    top: 50%;
    transform: translateY(-50%);
  }

  .progress {
    @include cryo-tube(20px);
    padding: 1px;
    border-radius: 10px;
    background-color: var(--hotbar-status-background-color);

    &.align-right {
      .label {
        left: 8px;
        right: unset;
      }

      .icon {
        right: 7px;
        left: unset;
      }
    }
  }

  .progress-bar {
    border-radius: 8px;
    height: 100%;
    background-image: linear-gradient(to bottom, var(--cryo-tube-shine-color), transparent 50%);
    background-color: var(--fluid-color);
    box-shadow: 0 0 9px color-mix(in srgb, var(--fluid-color) 45%, transparent);
    will-change: width;
    transition: ease width 0.2s;

    &.align-right {
      margin-left: auto;
    }
  }
</style>
