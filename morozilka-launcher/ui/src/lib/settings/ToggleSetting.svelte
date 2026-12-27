<script>
    import { createEventDispatcher } from "svelte";

    export let value;
    export let title;
    export let disabled;

    const dispatch = createEventDispatcher();
</script>

<label class="toggle-setting">
    <input class="checkbox" type="checkbox" bind:checked={value} disabled={disabled} on:change={e => dispatch("change", e)} />
    <span class="slider" />

    <div class="title">{title}</div>
</label>

<style>
    .toggle-setting {
        position: relative;
        padding-left: 30px;
        cursor: pointer;
        display: grid;
        grid-template-columns: max-content 1fr;
    }

    .title {
        color: var(--ice-white);
    }

    .slider {
        position: absolute;
        top: 2px;
        left: 0;
        right: 0;
        bottom: 0;
        background-color: rgba(125, 211, 252, 0.22);
        transition: ease 0.4s;
        height: 8px;
        border-radius: 4px;
        width: 22px;
        top: 50%;
        transform: translateY(-50%);
    }

    .slider::before {
        position: absolute;
        content: "";
        height: 12px;
        width: 12px;
        top: -2px;
        left: 0px;
        background-color: var(--ice-white);
        transition: ease 0.4s;
        border-radius: 50%;
    }

    .checkbox {
        display: none;
    }

    .checkbox:checked + .slider {
        background-color: rgba(0, 180, 216, 0.6);
    }

    .checkbox:checked + .slider::before {
        transform: translateX(10px);
        background-color: var(--ice-cyan);
        box-shadow: 0 0 8px var(--ice-cyan);
    }

    .checkbox:disabled + .slider {
        background-color: rgba(125, 211, 252, 0.1) !important;
    }

    .checkbox:disabled + .slider::before {
        transform: translateX(10px);
        background-color: #4B5E74;
        box-shadow: none;
    }
</style>
