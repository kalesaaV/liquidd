<script lang="ts">
    import {expoOut} from "svelte/easing";
    import {fade, fly} from "svelte/transition";
    import GlobalSettings from "../GlobalSettings.svelte";
    import ModuleCard from "../ModuleCard.svelte";
    import SearchField from "../SearchField.svelte";
    import Panel from "./Panel.svelte";
    import {type LayoutProps, SETTINGS} from "./layout";

    let {
        categories,
        groupedModules,
        searching,
        visibleModules,
        selectedModule,
        query = $bindable(),
        searchInput = $bindable(),
        onsearchkeydown,
        onbindchange
    }: LayoutProps = $props();

    const panels = $derived(categories
        .map(category => ({
            category,
            modules: (groupedModules[category.name] ?? [])
                .filter(module => !searching || visibleModules.includes(module))
        }))
        .filter(({category, modules}) => searching ? modules.length > 0 : modules.length > 0 || category.name === SETTINGS));
</script>

<div class="dropdown" in:fly|global={{duration: 320, y: -14, easing: expoOut}} out:fade|global={{duration: 120}}>
    <div class="search">
        <SearchField bind:query bind:input={searchInput} onkeydown={onsearchkeydown}/>
    </div>

    <div class="panels">
        {#each panels as {category, modules} (category.name)}
            <Panel {category}>
                {#if category.name === SETTINGS}
                    <GlobalSettings columns={1}/>
                {:else}
                    {#each modules as module (module.name)}
                        <ModuleCard
                                {module}
                                variant="row"
                                selected={module === selectedModule}
                                onbindchange={keyBind => onbindchange(module, keyBind)}
                        />
                    {/each}
                {/if}
            </Panel>
        {/each}
    </div>
</div>

<style lang="scss">
  .dropdown {
    position: absolute;
    inset: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 14px;
    padding: 64px 16px 16px;
  }

  .search {
    flex: 0 0 auto;
    width: 240px;
    border-radius: 10px;
    background-color: var(--clickgui-window-background-color);
  }

  .panels {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;
    align-content: flex-start;
    justify-content: center;
    gap: 10px;
  }
</style>
