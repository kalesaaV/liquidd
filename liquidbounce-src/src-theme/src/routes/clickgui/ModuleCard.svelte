<script lang="ts">
    import {onMount, untrack} from "svelte";
    import {expoOut} from "svelte/easing";
    import {slide} from "svelte/transition";
    import {getModuleSettings, setModuleEnabled, setModuleSettings} from "../../integration/rest";
    import type {BindSetting, ConfigurableSetting, InputBind, Module} from "../../integration/types";
    import {setItem} from "../../integration/persistent_storage";
    import {convertToSpacedString, spaceSeperatedNames} from "../../theme/theme_config";
    import {UNKNOWN_KEY} from "../../util/utils";
    import GenericSetting from "./setting/common/GenericSetting.svelte";
    import Toggle from "./setting/common/Toggle.svelte";
    import BindDisplay from "./setting/bind/BindDisplay.svelte";

    let {module, variant = "card", selected = false, onbindchange}: {
        module: Module;
        variant?: "card" | "row" | "line";
        selected?: boolean;
        onbindchange: (keyBind: InputBind) => void;
    } = $props();

    const path = untrack(() => `clickgui.${module.name}`);

    let element: HTMLElement;
    let configurable = $state<ConfigurableSetting | null>(null);
    let expanded = $state(false);

    const names = $derived([module.name, ...module.aliases]
        .map(name => $spaceSeperatedNames ? convertToSpacedString(name) : name));
    const description = $derived(names.length > 1
        ? `${module.description} (aka ${names.slice(1).join(", ")})`
        : module.description);

    async function fetchSettings() {
        const settings = await getModuleSettings(module.name);
        const bind = settings.value.find(setting => setting.name === "Bind") as BindSetting | undefined;
        if (bind) {
            onbindchange(bind.value);
        }
        configurable = settings;
    }

    async function updateSettings() {
        if (!configurable) {
            return;
        }

        await setModuleSettings(module.name, $state.snapshot(configurable));
        await fetchSettings();
    }

    async function setExpanded(value: boolean) {
        if (value) {
            await fetchSettings();
        }
        expanded = value;
    }

    async function toggleExpanded(event: MouseEvent) {
        event.preventDefault();
        event.stopPropagation();

        await setExpanded(!expanded);
        await setItem(path, expanded.toString());
    }

    $effect(() => {
        if (selected) {
            element.scrollIntoView({behavior: "smooth", block: "nearest"});
        }
    });

    onMount(() => {
        if (localStorage.getItem(path) === "true") {
            setExpanded(true);
        }
    });
</script>

<div class="card {variant}" class:enabled={module.enabled} class:expanded class:selected bind:this={element}>
    <div
            class="head"
            role="button"
            tabindex="-1"
            aria-pressed={module.enabled}
            onclick={() => setModuleEnabled(module.name, !module.enabled)}
            onkeydown={null}
            oncontextmenu={toggleExpanded}
    >
        <div class="title">
            <span class="name">{names[0]}</span>
            {#if module.keyBind.boundKey !== UNKNOWN_KEY}
                <span class="bind">
                    <BindDisplay boundKey={module.keyBind.boundKey} modifiers={module.keyBind.modifiers}/>
                </span>
            {/if}
        </div>
        {#if variant === "card"}
            <Toggle active={module.enabled}/>
        {/if}
        <div class="description">{description}</div>
        <button class="expand" aria-label="Expand settings" aria-expanded={expanded} onclick={toggleExpanded}></button>
    </div>

    {#if expanded && configurable}
        <div class="settings" transition:slide={{duration: 180, easing: expoOut}}>
            {#each configurable.value as setting, index (setting.name)}
                <GenericSetting {path} bind:setting={configurable.value[index]} on:change={updateSettings}/>
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">
  .card {
    flex: 0 0 auto;
    border: solid 1px var(--clickgui-module-border-color);
    border-radius: 12px;
    background-color: var(--clickgui-module-background-color);
    transition: border-color 0.15s var(--ease-out-cubic), background-color 0.15s var(--ease-out-cubic),
    box-shadow 0.15s var(--ease-out-cubic);

    &:hover {
      background-color: var(--clickgui-module-hover-background-color);
    }

    &.enabled {
      border-color: var(--clickgui-module-enabled-border-color);
      box-shadow: inset 0 0 18px var(--accent-subtle-background-color);
    }

    &.selected {
      border-color: var(--clickgui-module-highlight-color);
    }
  }

  .head {
    display: grid;
    grid-template-columns: 1fr max-content;
    align-items: center;
    gap: 5px 10px;
    padding: 11px 12px 10px 13px;
    cursor: pointer;
  }

  .title {
    display: flex;
    align-items: center;
    gap: 7px;
    min-width: 0;
  }

  .name {
    font-size: 13px;
    font-weight: 600;
    color: var(--clickgui-text-color);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    transition: color 0.15s var(--ease-out-cubic), transform 0.25s var(--ease-out-expo),
    text-shadow 0.15s var(--ease-out-cubic);

    .enabled & {
      color: var(--clickgui-module-enabled-color);
    }
  }

  .bind {
    flex: 0 0 auto;
    padding: 2px 6px;
    font-size: 10px;
    color: var(--clickgui-text-color);
    border: solid 1px var(--clickgui-input-border-color);
    border-radius: 5px;
    background-color: var(--clickgui-input-background-color);
  }

  .description {
    font-size: 11px;
    line-height: 14px;
    color: var(--clickgui-text-dimmed-color);
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    overflow: hidden;

    .expanded & {
      -webkit-line-clamp: unset;
      line-clamp: unset;
    }
  }

  .expand {
    justify-self: center;
    width: 28px;
    height: 14px;
    border: none;
    background: url("/img/clickgui/icon-settings-expand.svg") center / 9px no-repeat;
    opacity: 0.6;
    transform: rotate(-90deg);
    transition: transform 0.25s var(--ease-out-expo), opacity 0.15s var(--ease-out-cubic);
    cursor: pointer;

    &:hover {
      opacity: 1;
    }

    .expanded & {
      transform: rotate(0);
      opacity: 1;
    }
  }

  .settings {
    margin: 0 13px;
    padding: 5px 0 6px;
    border-top: solid 1px var(--clickgui-module-border-color);
  }

  .row,
  .line {
    border-color: transparent;
    border-radius: 8px;
    background-color: transparent;

    &.enabled {
      box-shadow: none;
    }

    &.enabled:not(.selected) {
      border-color: transparent;
    }

    .head {
      padding: 7px 8px 7px 10px;
    }

    .title {
      grid-area: 1 / 1;
    }

    .expand {
      grid-area: 1 / 2;
    }

    .description {
      grid-area: 2 / 1 / 3 / 3;
    }

    &:not(.expanded) .description {
      display: none;
    }

    .settings {
      margin: 0 10px;
    }
  }

  .row {
    .name {
      font-size: 12px;
      font-weight: 500;
    }

    &.enabled {
      background-color: var(--clickgui-category-active-background-color);
    }
  }

  .line {
    &:hover {
      background-color: transparent;

      .name {
        transform: translateX(5px);
        color: var(--clickgui-text-color);
      }
    }

    .name {
      font-size: 14px;
      font-weight: 500;
      color: var(--clickgui-text-dimmed-color);
    }

    &.enabled {
      .name {
        color: var(--clickgui-module-enabled-color);
        text-shadow: 0 0 12px var(--accent-color);
      }
    }
  }
</style>
