<script lang="ts">
    import type {ItemStack} from "../../../../integration/types";
    import {itemTextureUrl} from "../../../../integration/rest";

    let {itemStack}: {
        itemStack: ItemStack;
    } = $props();

    const durability = $derived(100 * (itemStack.maxDamage - itemStack.damage) / itemStack.maxDamage);
</script>

<div class="armor-status">
    <img src={itemTextureUrl(itemStack.identifier)} alt={itemStack.identifier}/>
    {#if itemStack.maxDamage > 0}
        <div class="durability">
            <div style="width: {durability}%"></div>
        </div>
    {:else if itemStack.count > 1}
        <span class="count">{itemStack.count}</span>
    {/if}
</div>

<style lang="scss">
  .armor-status {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 24px;
    height: 26px;

    img {
      width: 20px;
      height: 20px;
      image-rendering: pixelated;
    }
  }

  .durability {
    width: 20px;
    height: 3px;
    margin-top: 2px;
    overflow: hidden;
    border-radius: 2px;
    background-color: var(--targethud-armor-durability-background-color);

    div {
      height: 100%;
      border-radius: 2px;
      background-color: var(--targethud-armor-durability-color);
      transition: width 0.5s ease;
    }
  }

  .count {
    position: absolute;
    right: 0;
    bottom: 4px;
    font-size: 11px;
    font-weight: 600;
    color: var(--targethud-text-color);
    text-shadow: 1px 1px var(--item-count-shadow-color);
  }
</style>
