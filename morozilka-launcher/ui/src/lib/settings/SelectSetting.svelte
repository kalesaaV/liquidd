<script>
    import { createEventDispatcher } from "svelte";

    export let title;
    export let items;
    export let value;

    const dispatch = createEventDispatcher();
</script>

<div class="select-setting">
    <div class="title">{title}</div>
    <select class="select" bind:value={value} on:change={e => dispatch("change", e)}>
        {#each items as i}
            <option value={i.value}>{i.text}</option>
        {/each}
    </select>
</div>

<style>
    .select {
        width: 100%;
        background-color: var(--ice-inset);
        border: none;
        border-bottom: solid 1px var(--ice-cyan-deep);
        color: var(--ice-white);
        font-family: "Inter", sans-serif;
        padding: 5px;
        border-radius: 3px;
        cursor: pointer;
    }

    .title {
        color: var(--ice-white);
        margin-bottom: 5px;
    }

    .select-setting option {
        background-color: var(--ice-deep);
        color: var(--ice-white);
        font-family: monospace;
    }
</style>