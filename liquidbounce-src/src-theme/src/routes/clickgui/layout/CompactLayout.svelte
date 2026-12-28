<script lang="ts">
    import {expoOut} from "svelte/easing";
    import {fade, fly, scale} from "svelte/transition";
    import GlobalSettings from "../GlobalSettings.svelte";
    import ModuleCard from "../ModuleCard.svelte";
    import SearchField from "../SearchField.svelte";
    import {type LayoutProps, SETTINGS} from "./layout";

    let {
        categories,
        activeCategory,
        searching,
        visibleModules,
        columns,
        selectedModule,
        query = $bindable(),
        searchInput = $bindable(),
        onselect,
        onsearchkeydown,
        onbindchange
    }: LayoutProps = $props();
</script>

<div class="window" in:scale|global={{duration: 200, start: 0.97, easing: expoOut}} out:fade|global={{duration: 120}}>
    <div class="heading">
        <span class="category">{searching ? "Search" : activeCategory ?? ""}</span>
        {#if searching || activeCategory !== SETTINGS}
            <span class="amount">{visibleModules.length}</span>
        {/if}
        <div class="search">
            <SearchField bind:query bind:input={searchInput} onkeydown={onsearchkeydown}/>
        </div>
    </div>

    <div class="categories">
        {#each categories as {name, enabled} (name)}
            <button class="category" class:active={!searching && name === activeCategory} onclick={() => onselect(name)}>
                {name}
                {#if enabled}
                    <span class="count">{enabled}</span>
                {/if}
            </button>
        {/each}
    </div>

    {#key searching ? null : activeCategory}
        <div class="page" in:fly={{duration: 180, y: 10, easing: expoOut}}>
            {#if !searching && activeCategory === SETTINGS}
                <GlobalSettings/>
            {:else if visibleModules.length > 0}
                <div class="grid">
                    {#each columns as column, index (index)}
                        <div class="column">
                            {#each column as module (module.name)}
                                <ModuleCard
                                        {module}
                                        variant="line"
                                        selected={module === selectedModule}
                                        onbindchange={keyBind => onbindchange(module, keyBind)}
                                />
                            {/each}
                        </div>
                    {/each}
                </div>
            {:else if searching}
                <div class="placeholder">No modules found</div>
            {/if}
        </div>
    {/key}
</div>

<style lang="scss">
  .window {
    display: flex;
    flex-direction: column;
    width: 720px;
    height: 440px;
    max-width: 100%;
    max-height: 100%;
    overflow: hidden;
    border: solid 1px var(--glass-divider-color);
    border-radius: 14px;
    background-color: var(--clickgui-base-60-color);
    user-select: none;
  }

  .heading {
    display: flex;
    align-items: baseline;
    gap: 10px;
    padding: 22px 26px 6px;

    .category {
      font-size: 28px;
      font-weight: 300;
      letter-spacing: -0.02em;
      color: var(--clickgui-text-color);
    }

    .amount {
      font-size: 12px;
      font-variant-numeric: tabular-nums;
      color: var(--clickgui-category-active-color);
    }
  }

  .search {
    width: 170px;
    margin-left: auto;
    align-self: center;
  }

  .categories {
    display: flex;
    gap: 20px;
    padding: 8px 26px 0;
    border-bottom: solid 1px var(--glass-divider-color);
  }

  .category {
    position: relative;
    padding: 0 0 10px;
    border: none;
    background-color: transparent;
    font-family: "Inter", sans-serif;
    font-size: 10.5px;
    font-weight: 500;
    letter-spacing: 0.1em;
    text-transform: uppercase;
    color: var(--clickgui-text-dimmed-color);
    cursor: pointer;
    transition: color 0.15s var(--ease-out-cubic);

    &::after {
      content: "";
      position: absolute;
      left: 0;
      right: 0;
      bottom: -1px;
      height: 1px;
      background-color: var(--accent-color);
      box-shadow: 0 0 8px var(--accent-color);
      transform: scaleX(0);
      transform-origin: left;
      transition: transform 0.25s var(--ease-out-expo);
    }

    &:hover {
      color: var(--clickgui-text-color);
    }

    &.active {
      color: var(--clickgui-category-active-color);

      &::after {
        transform: scaleX(1);
      }
    }
  }

  .count {
    margin-left: 2px;
    font-size: 9px;
    letter-spacing: 0;
    color: var(--clickgui-category-active-color);
  }

  .page {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: 14px 14px 18px 16px;
    margin-right: 6px;

    &::-webkit-scrollbar {
      width: 3px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: var(--glass-divider-color);
    }
  }

  .grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 0 10px;
    align-items: start;
  }

  .placeholder {
    padding: 60px 0;
    text-align: center;
    font-size: 13px;
    color: var(--clickgui-text-dimmed-color);
  }
</style>
