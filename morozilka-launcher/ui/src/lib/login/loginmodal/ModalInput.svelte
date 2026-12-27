<script>
    export let icon;
    export let placeholder;
    export let value;

    export let characterLimit;
</script>

<div class="wrapper">
    <div class="icon">
        <img src="img/icon/icon-{icon}.svg" alt={icon}>
    </div>
    <input class="input" type="text" placeholder={placeholder} maxlength={characterLimit} bind:value>
</div>

<style>
    .wrapper {
        display: grid;
        grid-template-columns: max-content 1fr;
        background-color: var(--ice-inset);
        border: 1px solid var(--ice-line);
        padding: 8px;
        border-radius: 8px;
        column-gap: 14px;
        transition: ease border-color .2s, ease box-shadow .2s;
    }

    .wrapper:focus-within {
        border-color: var(--ice-cyan);
        box-shadow: 0 0 14px rgba(0, 229, 255, 0.3);
    }

    .icon {
        background: var(--cryo-gradient);
        height: 38px;
        width: 38px;
        border-radius: 6px;
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .input {
        background-color: transparent;
        border: none;
        font-size: 16px;
        font-family: "Inter", sans-serif;
        color: var(--ice-white);
        min-width: 0;
    }

    /* The wrapper shows the focus. */
    .input:focus {
        box-shadow: none;
    }
</style>