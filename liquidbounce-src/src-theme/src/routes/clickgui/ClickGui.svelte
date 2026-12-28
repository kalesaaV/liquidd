<script lang="ts">
    import type {InputBind, Module} from "../../integration/types";
    import {onMount, tick} from "svelte";
    import {getCategories, getModules, setModuleEnabled} from "../../integration/rest";
    import {groupByCategory} from "../../integration/util";
    import {listen} from "../../integration/ws";
    import {escapeLayer} from "../../integration/escape";
    import {persistentDataLoaded, setItem} from "../../integration/persistent_storage";
    import {type ClickGuiStyle, openings, searchAutoFocus, style} from "./clickgui_store";
    import ScaledClickGuiContent from "./ScaledClickGuiContent.svelte";
    import CompactLayout from "./layout/CompactLayout.svelte";
    import DropdownLayout from "./layout/DropdownLayout.svelte";
    import ModernLayout from "./layout/ModernLayout.svelte";
    import {SETTINGS} from "./layout/layout";

    const CATEGORY_KEY = "clickgui.category";
    const SETTINGS_ICON = "img/clickgui/icon-client.svg";
    const LAYOUTS: Record<ClickGuiStyle, { component: typeof ModernLayout; columns: number }> = {
        Dropdown: {component: DropdownLayout, columns: 1},
        Modern: {component: ModernLayout, columns: 2},
        Compact: {component: CompactLayout, columns: 3}
    };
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
    const Layout = $derived(LAYOUTS[$style].component);
    const columnCount = $derived(LAYOUTS[$style].columns);
    const columns = $derived(Array.from({length: columnCount}, (_, column) =>
        visibleModules.filter((_, index) => index % columnCount === column)));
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
            ArrowDown: columnCount,
            ArrowUp: -columnCount,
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
        {#key $style}
            <Layout
                    {categories}
                    {groupedModules}
                    {activeCategory}
                    searching={!!pureQuery}
                    {visibleModules}
                    {columns}
                    {selectedModule}
                    bind:query
                    bind:searchInput
                    onselect={selectCategory}
                    onsearchkeydown={handleSearchKeyDown}
                    onbindchange={handleBindChange}
            />
        {/key}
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
</style>
