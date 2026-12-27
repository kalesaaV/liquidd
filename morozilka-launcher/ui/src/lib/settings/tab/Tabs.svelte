<script>
    export let tabs;
    export let activeTab;
    export let label = tab => tab;
</script>

<div class="tabs">
    {#each tabs as t}
        <button class="tab" class:active={t === activeTab} on:click={() => activeTab = t}>{label(t)}</button>
    {/each}
</div>

<style>
    .tabs {
        flex: none;
        display: flex;
        background-color: var(--ice-inset);
        border: 1px solid var(--ice-line);
        border-radius: 8px;
        margin-bottom: 10px;
        overflow: hidden;
    }

    .tab {
        color: var(--ice-white);
        flex-basis: 100%;
        text-align: center;
        padding: 8px;
        background-color: transparent;
        border: none;
        border-bottom: solid 2px transparent;
        font-family: "Inter", sans-serif;
        font-size: 14px;
        cursor: pointer;
        transition: ease border-color .2s, ease background-color .2s, ease color .2s;
    }

    .tab:hover {
        background-color: rgba(125, 211, 252, 0.08);
    }

    .tab.active {
        border-color: var(--ice-cyan);
        background: linear-gradient(to top, rgba(0, 229, 255, 0.16), transparent);
        color: var(--ice-cyan);
        font-weight: 600;
    }
</style>