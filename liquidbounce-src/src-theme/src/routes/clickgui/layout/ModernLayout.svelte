<script lang="ts">
    import {expoOut} from "svelte/easing";
    import {fade, fly, scale} from "svelte/transition";
    import GlobalSettings from "../GlobalSettings.svelte";
    import ModuleCard from "../ModuleCard.svelte";
    import Sidebar from "../Sidebar.svelte";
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

<div class="window" in:scale|global={{duration: 320, start: 0.94, easing: expoOut}} out:fade|global={{duration: 120}}>
    <Sidebar
            {categories}
            active={searching ? null : activeCategory}
            bind:query
            bind:input={searchInput}
            {onselect}
            onkeydown={onsearchkeydown}
    />

    <div class="content">
        <div class="heading">
            <span class="category">{searching ? "Search" : activeCategory ?? ""}</span>
            {#if searching || activeCategory !== SETTINGS}
                <span class="amount">{visibleModules.length} modules</span>
            {/if}
        </div>

        {#key searching ? null : activeCategory}
            <div class="page" in:fly={{duration: 320, y: 12, easing: expoOut}}>
                {#if !searching && activeCategory === SETTINGS}
                    <GlobalSettings/>
                {:else if visibleModules.length > 0}
                    <div class="grid">
                        {#each columns as column, index (index)}
                            <div class="column">
                                {#each column as module (module.name)}
                                    <ModuleCard
                                            {module}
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
</div>

<style lang="scss">
  .window {
    display: flex;
    width: 780px;
    height: 460px;
    max-width: 100%;
    max-height: 100%;
    overflow: hidden;
    border: solid 1px var(--glass-border-color);
    border-radius: 16px;
    background-color: var(--clickgui-window-background-color);
    box-shadow: inset 0 1px 0 var(--glass-highlight-color), 0 18px 60px var(--clickgui-window-shadow-color);
    user-select: none;
  }

  .content {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
  }

  .heading {
    display: flex;
    align-items: baseline;
    gap: 10px;
    padding: 20px 20px 12px;

    .category {
      font-size: 17px;
      font-weight: 600;
      color: var(--clickgui-text-color);
    }

    .amount {
      font-size: 12px;
      color: var(--clickgui-text-dimmed-color);
    }
  }

  .page {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: 2px 10px 16px 20px;
    margin-right: 6px;

    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background-color: var(--glass-border-color);
    }
  }

  .grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
    align-items: start;
  }

  .column {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .placeholder {
    padding: 60px 0;
    text-align: center;
    font-size: 13px;
    color: var(--clickgui-text-dimmed-color);
  }
</style>
