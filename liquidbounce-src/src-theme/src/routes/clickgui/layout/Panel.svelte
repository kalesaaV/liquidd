<script lang="ts" module>
    let topZIndex = 0;
</script>

<script lang="ts">
    import {type Snippet, untrack} from "svelte";
    import {expoOut} from "svelte/easing";
    import {slide} from "svelte/transition";
    import {setItem} from "../../../integration/persistent_storage";
    import {scaleFactor} from "../clickgui_store";
    import ExpandArrow from "../setting/common/ExpandArrow.svelte";
    import type {Category} from "./layout";

    const FALLBACK_ICON = "img/clickgui/icon-client.svg";

    let {category, children}: {
        category: Category;
        children: Snippet;
    } = $props();

    const key = untrack(() => `clickgui.dropdown.${category.name}`);

    let config = $state<{ x: number; y: number; expanded: boolean }>(
        JSON.parse(localStorage.getItem(key) ?? "null") ?? {x: 0, y: 0, expanded: true}
    );
    let zIndex = $state(0);
    let grab: { x: number; y: number } | null = null;

    function save() {
        setItem(key, JSON.stringify(config));
    }

    function scaled(position: number) {
        return position * 2 / $scaleFactor;
    }

    function startDrag(event: MouseEvent) {
        if (event.button !== 0) {
            return;
        }
        grab = {x: scaled(event.clientX) - config.x, y: scaled(event.clientY) - config.y};
        zIndex = ++topZIndex;
    }

    function drag(event: MouseEvent) {
        if (grab) {
            config.x = scaled(event.clientX) - grab.x;
            config.y = scaled(event.clientY) - grab.y;
        }
    }

    function endDrag() {
        if (grab) {
            grab = null;
            save();
        }
    }

    function toggleExpanded(event: MouseEvent) {
        event.preventDefault();
        config.expanded = !config.expanded;
        save();
    }

    function showFallbackIcon(event: Event) {
        (event.currentTarget as HTMLImageElement).src = FALLBACK_ICON;
    }
</script>

<svelte:window onmousemove={drag} onmouseup={endDrag}/>

<div class="panel" style="transform: translate({config.x}px, {config.y}px); z-index: {zIndex}">
    <div class="header" role="presentation" onmousedown={startDrag} oncontextmenu={toggleExpanded}>
        <img src={category.icon} alt="" onerror={showFallbackIcon}>
        <span class="name">{category.name}</span>
        {#if category.enabled}
            <span class="count">{category.enabled}</span>
        {/if}
        <ExpandArrow bind:expanded={config.expanded} on:click={save}/>
    </div>

    {#if config.expanded}
        <div class="body" transition:slide={{duration: 380, easing: expoOut}}>
            {@render children()}
        </div>
    {/if}
</div>

<style lang="scss">
  .panel {
    position: relative;
    flex: 0 0 auto;
    width: 220px;
    overflow: hidden;
    border: solid 1px var(--glass-border-color);
    border-radius: 12px;
    background-color: var(--clickgui-window-background-color);
    box-shadow: inset 0 1px 0 var(--glass-highlight-color), 0 10px 30px var(--clickgui-window-shadow-color);
    user-select: none;
  }

  .header {
    display: flex;
    align-items: center;
    gap: 9px;
    height: 38px;
    padding: 0 12px;
    background-color: var(--clickgui-sidebar-background-color);
    cursor: grab;

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      filter: drop-shadow(0 0 4px var(--accent-color));
    }
  }

  .name {
    flex: 1;
    font-size: 13px;
    font-weight: 600;
    color: var(--clickgui-text-color);
  }

  .count {
    font-size: 11px;
    font-variant-numeric: tabular-nums;
    color: var(--clickgui-category-active-color);
  }

  .body {
    max-height: 264px;
    overflow-y: auto;
    padding: 4px;
    border-top: solid 1px var(--glass-divider-color);

    &::-webkit-scrollbar {
      width: 3px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: var(--glass-border-color);
    }
  }
</style>
