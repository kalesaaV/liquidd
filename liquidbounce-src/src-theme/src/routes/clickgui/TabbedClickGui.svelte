<script lang="ts">
    import ClickGui from "./ClickGui.svelte";
    import Tabs from "./tabs/Tabs.svelte";
    import {
        type ClickGuiStyle,
        darken,
        openings,
        os,
        scaleFactor,
        searchAutoFocus,
        snowfall,
        style
    } from "./clickgui_store";
    import type {ConfigurableSetting} from "../../integration/types";
    import {onMount} from "svelte";
    import {
        getClientInfo,
        getGameWindow,
        getModuleSettings,
        isScreenOpen,
        setHudEditorSelected,
        setTyping
    } from "../../integration/rest";
    import {listen} from "../../integration/ws";
    import type {ClickGuiValueChangeEvent, ScaleFactorChangeEvent} from "../../integration/events";
    import HudEditor from "./tabs/hud_editor/HudEditor.svelte";
    import {isClickGuiScreen, isTextEntry} from "../../util/utils";
    import {persistentDataLoaded, setItem} from "../../integration/persistent_storage";
    import Frost from "../../components/freezer/Frost.svelte";
    import IceFall from "../../components/freezer/IceFall.svelte";
    import {fade} from "svelte/transition";

    const TAB_KEY = "clickgui.tab";
    const CANVAS: Record<ClickGuiStyle, { width: number; height: number }> = {
        Dropdown: {width: 1220, height: 700},
        Modern: {width: 820, height: 520},
        Compact: {width: 820, height: 520}
    };
    const COMPACT_SHARE = 0.74;
    const MAX_SHARE = 0.94;

    const tabs = [
        {title: "ClickGUI", content: ClickGui},
        {title: "HUD Editor", content: HudEditor},
    ];

    let activeTab = $state(0);
    let tabRestored = false;
    let open = $state(false);
    let minecraftScaleFactor = $state(2);
    let clickGuiScaleFactor = $state(1);
    let innerWidth = $state(window.innerWidth);
    let innerHeight = $state(window.innerHeight);

    $effect(() => {
        const canvas = CANVAS[$style];
        const fit = Math.min(innerWidth / canvas.width, innerHeight / canvas.height);
        const largest = Math.max(fit * COMPACT_SHARE, Math.min(1, fit * MAX_SHARE));
        $scaleFactor = 2 * clickGuiScaleFactor * Math.min(minecraftScaleFactor / 2, largest);
    });

    $effect(() => {
        const title = tabs[activeTab].title;
        if (tabRestored) {
            setItem(TAB_KEY, title);
        }
    });

    async function restoreTab() {
        await persistentDataLoaded;
        const stored = tabs.findIndex(tab => tab.title === localStorage.getItem(TAB_KEY));
        if (stored >= 0) {
            activeTab = stored;
        }
        tabRestored = true;
    }

    function setOpen(value: boolean) {
        if (value && !open) {
            $openings++;
        }
        open = value;
    }

    /**
     * The client has to know whether the user is typing, otherwise key presses
     * that are meant for a text field are also handled as game input - see
     * `ModuleClickGui.isInSearchBar`.
     *
     * Focus events bubble, so tracking them here covers every text field of the
     * ClickGUI, including the ones rendered by the HUD editor.
     */
    async function handleFocusIn(event: FocusEvent) {
        await setTyping(isTextEntry(event.target));
    }

    async function handleFocusOut(event: FocusEvent) {
        // `relatedTarget` is the element that receives the focus, so moving
        // from one text field to another does not report a pause in typing.
        await setTyping(isTextEntry(event.relatedTarget));
    }

    function applyValues(configurable: ConfigurableSetting) {
        clickGuiScaleFactor = configurable.value.find(v => v.name === "Scale")?.value as number ?? 1;
        $style = configurable.value.find(v => v.name === "Style")?.value as ClickGuiStyle ?? "Modern";
        $searchAutoFocus = configurable.value.find(v => v.name === "SearchBarAutoFocus")?.value as boolean ?? true;
        $snowfall = configurable.value.find(v => v.name === "Snowfall")?.value as boolean ?? false;
    }

    onMount(async () => {
        await setHudEditorSelected(false);
        restoreTab();
        setOpen(await isScreenOpen());

        $os = (await getClientInfo()).os;

        const gameWindow = await getGameWindow();
        minecraftScaleFactor = gameWindow.scaleFactor;

        const clickGuiSettings = await getModuleSettings("ClickGUI");
        applyValues(clickGuiSettings);

        await setTyping(false);
    });

    listen("screen", event => setOpen(isClickGuiScreen(event.screen)));

    listen("scaleFactorChange", (e: ScaleFactorChangeEvent) => {
        minecraftScaleFactor = e.scaleFactor;
    });

    listen("clickGuiValueChange", (e: ClickGuiValueChangeEvent) => {
        applyValues(e.configurable);
    });
</script>

<svelte:window bind:innerWidth bind:innerHeight onfocusin={handleFocusIn} onfocusout={handleFocusOut}/>

<div
        class="tabbed-clickgui"
        class:darken={$darken}
>
    {#if open && $darken && $style !== "Compact"}
        <div class="chamber" out:fade|global={{duration: 150}}>
            {#if $snowfall}
                <IceFall/>
            {/if}
            <Frost/>
        </div>
    {/if}
    <Tabs {tabs} bind:activeTab/>
</div>

<style lang="scss">
  .tabbed-clickgui {
    overflow: hidden;
    position: absolute;
    inset: 0;
    transition: ease background-color .2s;

    &.darken {
      background-color: var(--clickgui-overlay-background-color);
    }
  }

  .chamber {
    position: absolute;
    inset: 0;
    pointer-events: none;
    contain: strict;
    will-change: transform;
  }
</style>
