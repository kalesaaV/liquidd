<script>
    import { fly } from "svelte/transition";
    import { createEventDispatcher } from "svelte";

    export let title;
    export let fill = false;

    const dispatch = createEventDispatcher();

    function handleHideClick(e) {
        dispatch("hideSettings");
    }
</script>

<div class="container" class:fill in:fly={{ y: -10, duration: 200 }} out:fly={{ y: -10, duration: 200 }}>
    <div class="header">
        <div class="title">{title}</div>
        <button class="button-hide" on:click={handleHideClick}>
            <img class="icon" src="img/icon/icon-button-close.svg" alt="hide">
        </button>
    </div>

    <slot name="tabs" />

    <div class="settings">
        <slot />
    </div>
</div>

<style>
    .container {
        width: 500px;
        position: fixed;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        background: var(--glass-bg);
        -webkit-backdrop-filter: var(--glass-blur);
        backdrop-filter: var(--glass-blur);
        border: 1px solid var(--glass-border);
        padding: 25px;
        border-radius: 12px;
        z-index: 1000;
        max-height: calc(100% - 100px);
        overflow: hidden;
        display: flex;
        flex-direction: column;
        box-shadow: var(--glass-shadow), 0 0 40px rgba(0, 180, 216, 0.18);
    }

    .container.fill {
        height: calc(100% - 100px);
    }

    .header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
    }

    .title {
        font-size: 16px;
        font-weight: 600;
        letter-spacing: 0.5px;
        color: var(--ice-white);
    }

    .button-hide {
        background-color: transparent;
        border: none;
        cursor: pointer;
        transition: ease filter .2s;
    }

    .button-hide:hover {
        filter: drop-shadow(0 0 6px var(--thaw));
    }

    .settings {
        background-color: var(--ice-inset);
        border: 1px solid var(--ice-line);
        padding: 12px;
        border-radius: 8px;
        display: flex;
        flex-direction: column;
        row-gap: 20px;
        flex: 1;
        overflow: auto;
    }
</style>