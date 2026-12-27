<script>
    export let title;
    export let unbounded = false;
</script>

<div class="wrapper">
    <div class="title-wrapper">
        <span class="title">{title}</span>
        <slot name="title-element" />
    </div>
    <div class="wrapped-settings" class:unbounded>
        <slot />
    </div>
</div>

<style>
    .title-wrapper {
        display: grid;
        grid-template-columns: 1fr max-content;
    }

    .title {
        color: var(--ice-white);
        margin-bottom: 5px;
    }

    .wrapped-settings {
        background-color: var(--ice-inset);
        border-radius: 6px;
    }

    .wrapped-settings:not(:empty) {
        padding: 10px;
        border-bottom: solid 1px var(--ice-cyan-deep);
        display: grid;
        grid-template-rows: max-content;
        row-gap: 5px;
        max-height: 150px;
        overflow: auto;
    }

    .wrapped-settings.unbounded {
        max-height: none;
        overflow: visible;
    }
</style>