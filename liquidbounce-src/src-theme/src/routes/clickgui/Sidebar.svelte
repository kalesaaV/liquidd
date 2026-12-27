<script lang="ts">
    import Logo from "../../components/Logo.svelte";
    import Thermometer from "../../components/freezer/Thermometer.svelte";

    const ROW_HEIGHT = 36;
    const FALLBACK_ICON = "img/clickgui/icon-client.svg";

    let {categories, active, query = $bindable(), input = $bindable(), onselect, onkeydown}: {
        categories: { name: string; icon: string; enabled: number | null }[];
        active: string | null;
        query: string;
        input: HTMLInputElement | undefined;
        onselect: (category: string) => void;
        onkeydown: (event: KeyboardEvent) => void;
    } = $props();

    const activeIndex = $derived(categories.findIndex(category => category.name === active));

    function showFallbackIcon(event: Event) {
        (event.currentTarget as HTMLImageElement).src = FALLBACK_ICON;
    }
</script>

<div class="sidebar">
    <Logo size={36}/>

    <label class="search">
        <img src="img/menu/icon-search.svg" alt="">
        <input
                type="text"
                placeholder="Search"
                spellcheck="false"
                bind:value={query}
                bind:this={input}
                {onkeydown}
        >
    </label>

    <div class="categories">
        {#if activeIndex >= 0}
            <div class="indicator" style="height: {ROW_HEIGHT}px; transform: translateY({activeIndex * ROW_HEIGHT}px)"></div>
        {/if}
        {#each categories as {name, icon, enabled} (name)}
            <button
                    class="category"
                    class:active={name === active}
                    style="height: {ROW_HEIGHT}px"
                    onclick={() => onselect(name)}
            >
                <img src={icon} alt="" onerror={showFallbackIcon}>
                <span class="name">{name}</span>
                {#if enabled}
                    <span class="count">{enabled}</span>
                {/if}
            </button>
        {/each}
    </div>

    <div class="chamber">
        <span>Chamber</span>
        <Thermometer/>
    </div>
</div>

<style lang="scss">
  .sidebar {
    display: flex;
    flex-direction: column;
    gap: 14px;
    width: 196px;
    flex: 0 0 auto;
    padding: 18px 14px 14px;
    background-color: var(--clickgui-sidebar-background-color);
    border-right: solid 1px var(--glass-divider-color);
  }

  .search {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 0 10px;
    border: solid 1px var(--glass-divider-color);
    border-radius: 10px;
    background-color: var(--clickgui-input-background-color);
    transition: border-color 0.2s ease, box-shadow 0.2s ease;

    &:focus-within {
      border-color: var(--accent-color);
      box-shadow: 0 0 10px var(--accent-subtle-background-color);
    }

    img {
      width: 12px;
      height: 12px;
      opacity: 0.7;
    }

    input {
      flex: 1;
      min-width: 0;
      padding: 8px 0;
      border: none;
      background-color: transparent;
      font-family: "Inter", sans-serif;
      font-size: 12px;
      color: var(--clickgui-text-color);

      &::placeholder {
        color: var(--clickgui-text-dimmed-color);
      }
    }
  }

  .categories {
    position: relative;
    flex: 1;
    min-height: 0;
    overflow-y: auto;

    &::-webkit-scrollbar {
      width: 0;
    }
  }

  .indicator {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    border-radius: 10px;
    background-color: var(--clickgui-category-active-background-color);
    transition: transform 0.28s cubic-bezier(0.23, 1, 0.32, 1);

    &::before {
      content: "";
      position: absolute;
      top: 9px;
      bottom: 9px;
      left: 0;
      width: 3px;
      border-radius: 3px;
      background-color: var(--accent-color);
      box-shadow: 0 0 8px var(--accent-color);
    }
  }

  .category {
    position: relative;
    display: flex;
    align-items: center;
    gap: 11px;
    width: 100%;
    padding: 0 12px 0 14px;
    border: none;
    border-radius: 10px;
    background-color: transparent;
    font-family: "Inter", sans-serif;
    font-size: 13px;
    font-weight: 500;
    color: var(--clickgui-text-dimmed-color);
    cursor: pointer;
    transition: color 0.2s ease, background-color 0.2s ease;

    img {
      width: 15px;
      height: 15px;
      object-fit: contain;
      opacity: 0.7;
      transition: opacity 0.2s ease, filter 0.2s ease;
    }

    &:hover {
      color: var(--clickgui-text-color);
      background-color: var(--clickgui-category-hover-background-color);
    }

    &.active {
      color: var(--clickgui-text-color);
      background-color: transparent;

      img {
        opacity: 1;
        filter: drop-shadow(0 0 4px var(--accent-color));
      }
    }
  }

  .name {
    flex: 1;
    text-align: left;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .count {
    font-size: 11px;
    font-variant-numeric: tabular-nums;
    color: var(--clickgui-category-active-color);
  }

  .chamber {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 9px 4px 0;
    border-top: solid 1px var(--glass-divider-color);
    font-size: 11px;
    font-weight: 500;
    color: var(--clickgui-text-dimmed-color);
  }
</style>
