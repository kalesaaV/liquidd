<script lang="ts">
    import {onMount, tick} from "svelte";
    import type {Module} from "../../../integration/types";
    import {getModules} from "../../../integration/rest";
    import {listen} from "../../../integration/ws";
    import {getTextWidth} from "../../../integration/text_measurement";
    import {flip} from "svelte/animate";
    import {fly} from "svelte/transition";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import type {HudArrayListSettings} from "../components";

    export let settings: { [name: string]: any };

    let cSettings = settings as HudArrayListSettings;

    let enabledModules: Module[] = [];

    async function updateEnabledModules() {
        const modules = await getModules();
        const visibleModules = modules.filter(m => m.enabled && !m.hidden);

        const modulesWithWidths = visibleModules.map(module => {
            const formattedName = $spaceSeperatedNames ? convertToSpacedString(module.name) : module.name;
            const fullName = module.tag == null || !cSettings.showTags
                ? formattedName
                : formattedName + " " + module.tag;

            return {
                ...module,
                width: getTextWidth(fullName, "500 14px Inter")
            };
        });

        modulesWithWidths.sort((a, b) => cSettings.order === "Ascending" ? a.width - b.width : b.width - a.width);

        enabledModules = modulesWithWidths;
        await tick();
    }

    $: if (cSettings !== settings) {
        cSettings = settings as HudArrayListSettings;
        updateEnabledModules();
    }

    spaceSeperatedNames.subscribe(async () => {
        await updateEnabledModules();
    });

    onMount(async () => {
        await updateEnabledModules();
    });

    listen("moduleToggle", async () => {
        await updateEnabledModules();
    });

    listen("refreshArrayList", async () => {
        await updateEnabledModules();
    });
</script>

<div class="arraylist">
    {#each enabledModules as {name, tag} (name)}
        <div
                class="module"
                class:left={cSettings.itemAlignment === "Left"}
                animate:flip={{ duration: 240 }}
                transition:fly={{ x: cSettings.itemAlignment === "Left" ? -50 : 50, duration: 220 }}
        >
            {$spaceSeperatedNames ? convertToSpacedString(name) : name}
            {#if tag && cSettings.showTags}
                <span class="tag"> {tag}</span>
            {/if}
        </div>
    {/each}
</div>

<style lang="scss">

  .module {
    position: relative;
    margin: 0 0 3px auto;
    background-color: var(--arraylist-background-color);
    color: var(--arraylist-text-color);
    font-size: 13px;
    border: solid 1px var(--arraylist-border-color);
    border-radius: 8px;
    padding: 4px 13px 4px 10px;
    width: max-content;
    font-weight: 500;

    &::after {
      content: "";
      position: absolute;
      top: 4px;
      bottom: 4px;
      right: 3px;
      width: 3px;
      border-radius: 3px;
      background-color: var(--arraylist-glow-color);
      box-shadow: 0 0 8px var(--arraylist-glow-color);
    }

    &.left {
      margin: 0 auto 3px 0;
      padding: 4px 10px 4px 13px;

      &::after {
        left: 3px;
        right: auto;
      }
    }
  }

  .tag {
    color: var(--arraylist-tag-color);
  }
</style>
