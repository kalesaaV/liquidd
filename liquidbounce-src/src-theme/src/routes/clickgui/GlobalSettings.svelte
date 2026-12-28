<script lang="ts">
    import {onMount} from "svelte";
    import type {ConfigurableSetting} from "../../integration/types";
    import {getGlobalSettings, setGlobalSettings} from "../../integration/rest";
    import GenericSetting from "./setting/common/GenericSetting.svelte";

    let {columns = 2}: {
        columns?: number;
    } = $props();

    let globalSettings = $state<ConfigurableSetting | null>(null);

    async function fetchGlobalSettings() {
        globalSettings = await getGlobalSettings();
    }

    async function updateGlobalSettings() {
        if (!globalSettings) return;

        await setGlobalSettings($state.snapshot(globalSettings));
        await fetchGlobalSettings();
    }

    onMount(() => {
        fetchGlobalSettings();
    });
</script>

{#if globalSettings}
    <div class="settings" style="columns: {columns}">
        {#each globalSettings.value as _, i (globalSettings.value[i].name)}
            <div class="card">
                <GenericSetting
                        path="clickgui.settings"
                        bind:setting={globalSettings.value[i]}
                        on:change={updateGlobalSettings}
                />
            </div>
        {/each}
    </div>
{/if}

<style lang="scss">
  .settings {
    column-gap: 10px;
  }

  .card {
    break-inside: avoid;
    margin-bottom: 10px;
    padding: 5px 13px;
    border: solid 1px var(--clickgui-module-border-color);
    border-radius: 12px;
    background-color: var(--clickgui-module-background-color);
  }
</style>
