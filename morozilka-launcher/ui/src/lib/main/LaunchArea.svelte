<script>
    import { createEventDispatcher } from "svelte";
    import ButtonLaunchArea from "./ButtonLaunchArea.svelte";
    import Instances from "./Instances.svelte";
    import { _ } from "svelte-i18n";

    export let versionInfo;
    export let mcVersion;
    export let lbVersion;
    export let instances = [];
    export let instance = null;
    export let canLaunch = true;

    const dispatch = createEventDispatcher();

    function parseChangelog(text) {
        text = text.replaceAll("[a]", "&bull;");
        text = text.replaceAll("[i]", "&bull;");
        text = text.replaceAll("[b]", "&bull;");
        text = text.replaceAll("[r]", "&bull;");

        return text;
    }
</script>

<div class="launch-area">
    <div class="version-info">
        <div class="banner" style="background-image: linear-gradient(to bottom, transparent 35%, rgba(6, 11, 20, 0.88)), url({versionInfo.bannerUrl});">
            <div class="title">{versionInfo.title}</div>
            <div class="date">{versionInfo.date}</div>
        </div>
    </div>

    <pre class="description">
        {@html parseChangelog(versionInfo.description)}
    </pre>

    <div class="instances">
        <Instances {instances} {lbVersion} {mcVersion} bind:instance on:showVersionSelect />
    </div>

    {#if instance}
        <div class="running-button-wrapper">
            <ButtonLaunchArea text={$_("launch.terminate")} kind="thaw" on:click={() => dispatch("terminate")} />
            <ButtonLaunchArea text={$_("launch.log")} kind="plain" on:click={() => dispatch("showClientLog")} />
        </div>
    {:else}
        <ButtonLaunchArea
                text={$_("launch.launch")}
                disabled={!canLaunch}
                on:click={() => dispatch("launch")}
        />
    {/if}
</div>

<style>
    .launch-area {
        flex-direction: column;
        display: flex;
        row-gap: 20px;
        max-height: 100%;
        /* Room for the glow of the cryo switch. */
        margin: -10px;
        padding: 10px;
        overflow: hidden;
    }

    .version-info .banner {
        border-radius: 12px;
        border: 1px solid var(--glass-border);
        height: 100px;
        background-size: cover;
        background-position: center;
        overflow: hidden;
        position: relative;
        display: flex;
        align-items: flex-end;
    }

    .version-info .banner .title {
        font-weight: 600;
        color: var(--ice-white);
        font-size: 17px;
        margin: 10px 16px;
        text-shadow: 0 0 12px rgba(0, 229, 255, 0.6);
    }

    .version-info .date {
        font-size: 12px;
        padding: 5px 12px;
        background-color: rgba(6, 11, 20, 0.7);
        border: 1px solid var(--ice-line);
        color: var(--ice-blue);
        border-radius: 4px;
        position: absolute;
        top: 8px;
        right: 8px;
    }

    .description {
        flex: 1;
        min-height: 64px;
        font-size: 12px;
        color: var(--ice-dim);
        overflow: auto;
        white-space: pre-line;
        font-family: "Inter", sans-serif;
        font-weight: 400;
        font-size: 12px;
        overflow-x: hidden;
    }

    .instances {
        max-height: 45vh;
        overflow-y: auto;
        padding-inline-end: 8px;
        scrollbar-gutter: stable;
    }

    .running-button-wrapper {
        display: grid;
        grid-template-columns: 1fr max-content;
        column-gap: 10px;
    }
</style>
