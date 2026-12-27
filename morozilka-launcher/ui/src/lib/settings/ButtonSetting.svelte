<script>
    import { createEventDispatcher } from "svelte";

    export let text;
    /** `cryo` for the main action, `thaw` for one that removes or risks something, `plain` for the rest. */
    export let kind = "cryo";
    export let disabled = false;
    /** Sized like the news "Read more" button, to sit inside a row. */
    export let small = false;

    const dispatch = createEventDispatcher();
</script>

<button {disabled} class="button {kind}" class:small type="button" on:click={e => dispatch("click", e)}>{text}</button>

<style>
    .button {
        font-family: "Inter", sans-serif;
        font-size: 14px;
        border-radius: 6px;
        padding: 7px 12px;
        transition: ease filter .2s, ease opacity .2s, ease box-shadow .2s;
        cursor: pointer;
        border: 1px solid transparent;
        font-weight: 600;
    }

    .button.cryo {
        background: var(--cryo-gradient);
        border-color: rgba(240, 249, 255, 0.45);
        color: var(--ice-ink);
    }

    .button.cryo:hover {
        box-shadow: var(--cryo-glow);
    }

    .button.thaw {
        background: linear-gradient(135deg, var(--thaw-deep), var(--thaw));
        border-color: rgba(255, 180, 195, 0.45);
        color: var(--ice-white);
    }

    .button.thaw:hover {
        box-shadow: 0 0 18px rgba(255, 92, 122, 0.45);
    }

    .button.plain {
        background: var(--ice-inset);
        border-color: var(--glass-border);
        color: var(--ice-white);
    }

    .button.plain:hover {
        background: rgba(125, 211, 252, 0.16);
    }

    .button.small {
        font-size: 12px;
        border-radius: 4px;
        height: 30px;
        padding: 0 10px;
    }

    .button:hover {
        filter: brightness(108%);
    }

    .button:disabled {
        pointer-events: none;
        opacity: .5;
        filter: saturate(0.4);
    }
</style>
