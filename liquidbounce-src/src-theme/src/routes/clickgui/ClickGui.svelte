<script lang="ts">
    import type {InputBind, Module} from "../../integration/types";
    import {onMount, tick} from "svelte";
    import {fly, scale} from "svelte/transition";
    import {getCategories, getModules, setModuleEnabled} from "../../integration/rest";
    import {groupByCategory} from "../../integration/util";
    import {listen} from "../../integration/ws";
    import {escapeLayer} from "../../integration/escape";
    import {persistentDataLoaded, setItem} from "../../integration/persistent_storage";
    import {openings, searchAutoFocus} from "./clickgui_store";
    import GlobalSettings from "./GlobalSettings.svelte";
    import ModuleCard from "./ModuleCard.svelte";
    import ScaledClickGuiContent from "./ScaledClickGuiContent.svelte";
    import Sidebar from "./Sidebar.svelte";

    const CATEGORY_KEY = "clickgui.category";
    const SETTINGS = "Settings";
    const SETTINGS_ICON = "img/clickgui/icon-client.svg";
    const COLUMNS = 2;
    const CATEGORY_ORDER = ["Combat", "Movement", "Render", "Player", "Misc", "World", "Exploit", "Fun"];

    let modules = $state<Module[]>([]);
    let icons = $state<Record<string, string>>({});
    let activeCategory = $state<string | null>(null);
    let query = $state("");
    let selectedIndex = $state(0);
    let searchInput = $state<HTMLInputElement>();
    let clickGuiElement: HTMLElement;

    const searchableModules = $derived(modules.map(module => ({
        module,
        names: [module.name, ...module.aliases].map(name => name.toLowerCase())
    })));
    const pureQuery = $derived(query.toLowerCase().replaceAll(" ", ""));
    const groupedModules = $derived(groupByCategory(modules));
    const categories = $derived([
        ...Object.entries(groupedModules)
            .sort(([a], [b]) => categoryRank(a) - categoryRank(b))
            .map(([name, modules]) => ({
                name,
                icon: icons[name] ?? `img/clickgui/icon-${name.toLowerCase()}.svg`,
                enabled: modules.filter(module => module.enabled).length
            })),
        {name: SETTINGS, icon: SETTINGS_ICON, enabled: null}
    ]);
    const visibleModules = $derived(pureQuery
        ? searchableModules.filter(({names}) => names.some(name => name.includes(pureQuery))).map(({module}) => module)
        : groupedModules[activeCategory ?? ""] ?? []);
    const columns = $derived(Array.from({length: COLUMNS}, (_, column) =>
        visibleModules.filter((_, index) => index % COLUMNS === column)));
    const selectedModule = $derived(pureQuery ? visibleModules[selectedIndex] : undefined);

    const layer = escapeLayer(() => query = "");

    $effect(() => layer.setOpen(!!query));

    $effect(() => {
        pureQuery;
        selectedIndex = 0;
    });

    $effect(() => {
        if ($openings) {
            handleOpening();
        }
    });

    /** Categories added by add-ons follow the built-in ones. */
    function categoryRank(name: string): number {
        const rank = CATEGORY_ORDER.indexOf(name);
        return rank < 0 ? CATEGORY_ORDER.length : rank;
    }

    async function handleOpening() {
        clickGuiElement.animate([
            {opacity: 0, transform: "scale(0.94) translateY(14px)"},
            {opacity: 1, transform: "none"}
        ], {duration: 260, easing: "cubic-bezier(0.16, 1, 0.3, 1)"});

        await tick();
        if ($searchAutoFocus) {
            searchInput?.focus();
        }
    }

    function selectCategory(category: string) {
        query = "";
        activeCategory = category;
        setItem(CATEGORY_KEY, category);
    }

    function handleBindChange(module: Module, keyBind: InputBind) {
        module.keyBind = keyBind;
    }

    async function handleSearchKeyDown(event: KeyboardEvent) {
        if (!selectedModule) {
            return;
        }

        const steps: Record<string, number> = {
            ArrowDown: COLUMNS,
            ArrowUp: -COLUMNS,
            Tab: event.shiftKey ? -1 : 1
        };
        const step = steps[event.key];
        if (step) {
            event.preventDefault();
            selectedIndex = Math.max(0, Math.min(selectedIndex + step, visibleModules.length - 1));
        } else if (event.key === "Enter") {
            await setModuleEnabled(selectedModule.name, !selectedModule.enabled);
        }
    }

    function handleWindowKeyDown() {
        if ($searchAutoFocus && document.activeElement === document.body) {
            searchInput?.focus();
        }
    }

    listen("moduleToggle", event => {
        const module = modules.find(module => module.name === event.moduleName);
        if (module) {
            module.enabled = event.enabled;
        }
    });

    onMount(async () => {
        const [loadedModules, loadedCategories] = await Promise.all([getModules(), getCategories(), persistentDataLoaded]);
        icons = Object.fromEntries(
            loadedCategories
                .filter(category => category.icon)
                .map(category => [category.name, category.icon!])
        );
        modules = loadedModules;

        const storedCategory = localStorage.getItem(CATEGORY_KEY);
        activeCategory = categories.find(category => category.name === storedCategory)?.name ?? categories[0].name;

        if ($searchAutoFocus) {
            searchInput?.focus();
        }
    });
</script>

<svelte:window onkeydown={handleWindowKeyDown}/>

<ScaledClickGuiContent>
    <div class="clickgui" bind:this={clickGuiElement}>
        <div class="window" transition:scale|global={{duration: 200, start: 0.95}}>
            <Sidebar
                    {categories}
                    active={pureQuery ? null : activeCategory}
                    bind:query
                    bind:input={searchInput}
                    onselect={selectCategory}
                    onkeydown={handleSearchKeyDown}
            />

            <div class="content">
                <div class="heading">
                    <span class="category">{pureQuery ? "Search" : activeCategory ?? ""}</span>
                    {#if pureQuery || activeCategory !== SETTINGS}
                        <span class="amount">{visibleModules.length} modules</span>
                    {/if}
                </div>

                {#key pureQuery ? null : activeCategory}
                    <div class="page" in:fly={{duration: 220, y: 12}}>
                        {#if !pureQuery && activeCategory === SETTINGS}
                            <GlobalSettings/>
                        {:else if visibleModules.length > 0}
                            <div class="grid">
                                {#each columns as column, index (index)}
                                    <div class="column">
                                        {#each column as module (module.name)}
                                            <ModuleCard
                                                    {module}
                                                    selected={module === selectedModule}
                                                    onbindchange={keyBind => handleBindChange(module, keyBind)}
                                            />
                                        {/each}
                                    </div>
                                {/each}
                            </div>
                        {:else if pureQuery}
                            <div class="placeholder">No modules found</div>
                        {/if}
                    </div>
                {/key}
            </div>
        </div>
    </div>
</ScaledClickGuiContent>

<style lang="scss">
  .clickgui {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 12px;
  }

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
