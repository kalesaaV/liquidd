<script>
    import { createEventDispatcher } from "svelte";

    export let text;
    export let primary;
    export let disabled = false;

    const dispatch = createEventDispatcher();
</script>

<button class="button" class:primary type="button" {disabled} on:click={e => dispatch("click", e)}>{text}</button>

<style>
    .button {
        background-color: var(--ice-inset);
        border: 1px solid var(--glass-border);
        font-family: "Inter", sans-serif;
        padding: 18px;
        color: var(--ice-white);
        font-size: 16px;
        font-weight: 600;
        border-radius: 8px;
        cursor: pointer;
        margin: 0 20px;
        transition: ease background-color .2s, ease box-shadow .2s;
    }

    .button:hover {
        background-color: rgba(125, 211, 252, 0.16);
    }

    .button.primary {
        background: var(--cryo-gradient);
        border-color: rgba(240, 249, 255, 0.55);
        color: var(--ice-ink);
        box-shadow: var(--cryo-glow), inset 0 2px 0 rgba(240, 249, 255, 0.5);
    }

    .button.primary:hover {
        box-shadow: 0 0 30px rgba(0, 229, 255, 0.75), inset 0 2px 0 rgba(240, 249, 255, 0.6);
    }

    .button:disabled {
        opacity: 0.6;
        cursor: default;
    }
</style>
