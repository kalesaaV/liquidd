<script lang="ts">
    import {fly} from "svelte/transition";

    let {title, icon, index, compact = false, onclick, onmouseenter}: {
        title: string;
        icon: string;
        index: number;
        compact?: boolean;
        onclick: () => void;
        onmouseenter?: () => void;
    } = $props();
</script>

<button
        class="title-button"
        class:compact
        {onclick}
        {onmouseenter}
        in:fly|global={{duration: 320, y: 18, delay: 60 + index * 45}}
>
    <span
            class="icon"
            style="mask-image: url('{location.origin}{location.pathname}/img/menu/icon-{icon}.svg')"
    ></span>
    <span>{title}</span>
</button>

<style lang="scss">
  @use "../../../freezer" as *;

  .title-button {
    @include glass(18px);
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    height: 80px;
    overflow: hidden;
    font-family: "Inter", sans-serif;
    font-size: 23px;
    font-weight: 600;
    color: var(--menu-text-color);
    background-color: var(--menu-title-button-background-color);
    cursor: pointer;
    transition: background-color 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease, scale 0.2s ease;

    &::after {
      content: "";
      position: absolute;
      inset: 0;
      background-image: linear-gradient(105deg, transparent 40%, var(--glass-highlight-color) 50%, transparent 60%);
      transform: translateX(-100%);
    }

    &:hover {
      background-color: var(--menu-title-button-hover-background-color);
      border-color: var(--accent-color);
      box-shadow: inset 0 1px 0 var(--glass-highlight-color), 0 0 26px var(--accent-subtle-background-color);
      scale: 1.015;

      .icon {
        background-color: var(--menu-title-button-icon-hover-color);
      }

      &::after {
        transform: translateX(100%);
        transition: transform 0.6s ease;
      }
    }

    &:active {
      scale: 0.99;
    }
  }

  .compact {
    height: 68px;
    font-size: 20px;

    .icon {
      width: 24px;
      height: 24px;
    }
  }

  .icon {
    width: 30px;
    height: 30px;
    background-color: var(--menu-title-button-icon-color);
    mask-position: center;
    mask-repeat: no-repeat;
    mask-size: contain;
    transition: background-color 0.2s ease;
  }
</style>
