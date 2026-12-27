<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import Toggle from "./Toggle.svelte";

    export let value: boolean;
    export let name: string;

    const dispatch = createEventDispatcher();
</script>

<label class="switch-container">
    <input type="checkbox" bind:checked={value} on:change={() => dispatch("change")}/>
    <span class="name">{name}</span>
    <Toggle active={value}/>
</label>

<style lang="scss">

  .switch-container {
    display: flex;
    align-items: center;
    column-gap: 8px;
    cursor: pointer;
  }

  input {
    display: none;
  }

  .name {
    flex: 1;
    min-width: 0;
    font-weight: 500;
    color: var(--clickgui-text-color);
    font-size: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
</style>
