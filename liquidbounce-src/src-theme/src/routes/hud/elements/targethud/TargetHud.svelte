<script lang="ts">
    import {onDestroy} from "svelte";
    import {fly} from "svelte/transition";
    import {listen} from "../../../../integration/ws";
    import type {ItemStack, PlayerData} from "../../../../integration/types";
    import {REST_BASE} from "../../../../integration/host";
    import ArmorStatus from "./ArmorStatus.svelte";
    import HealthTube from "./HealthTube.svelte";

    const HIDE_DELAY_MILLIS = 1000;
    const HURT_FLASH_MILLIS = 380;

    let target = $state<PlayerData | null>(null);
    let avatarElement = $state<HTMLElement>();
    let hideTimeout: number;

    const items = $derived(target
        ? [...target.armorItems].reverse().concat(target.mainHandStack, target.offHandStack).filter(isPresent)
        : []);

    function isPresent(stack: ItemStack) {
        return stack.count > 0 && stack.identifier !== "minecraft:air";
    }

    function flashAvatar() {
        avatarElement?.animate([
            {filter: "brightness(1.9) saturate(0.4)", transform: "scale(0.92)"},
            {filter: "none", transform: "none"}
        ], {duration: HURT_FLASH_MILLIS, easing: "ease-out"});
    }

    listen("targetChange", event => {
        const hurt = event.target && target?.uuid === event.target.uuid
            && event.target.actualHealth < target.actualHealth;
        target = event.target;
        if (hurt) {
            flashAvatar();
        }

        clearTimeout(hideTimeout);
        hideTimeout = setTimeout(() => target = null, HIDE_DELAY_MILLIS);
    });

    onDestroy(() => clearTimeout(hideTimeout));
</script>

{#if target}
    <div class="targethud" transition:fly={{y: -10, duration: 180}}>
        <div class="avatar" bind:this={avatarElement}>
            <img src="{REST_BASE}/api/v1/client/resource/skin?uuid={target.uuid}" alt=""/>
        </div>

        <div class="details">
            <div class="heading">
                <span class="name">{target.username}</span>
                <span class="health">{(target.actualHealth + target.absorption).toFixed(1)}</span>
            </div>
            <div class="items">
                {#each items as itemStack, index (index)}
                    <ArmorStatus {itemStack}/>
                {:else}
                    <span class="unarmored">No armor</span>
                {/each}
            </div>
            <HealthTube health={target.actualHealth} absorption={target.absorption} maxHealth={target.maxHealth}/>
        </div>
    </div>
{/if}

<style lang="scss">
  @use "../../../../freezer" as *;

  .targethud {
    @include glass(14px);
    display: flex;
    gap: 11px;
    width: 236px;
    padding: 9px 12px 9px 9px;
  }

  .avatar {
    flex: 0 0 auto;
    position: relative;
    width: 58px;
    height: 58px;
    overflow: hidden;
    border: solid 1px var(--glass-border-color);
    border-radius: 10px;
    background-image: url("/img/steve.png");
    background-repeat: no-repeat;
    background-size: cover;
    image-rendering: pixelated;

    // Face is the 8x8 square at (8, 8) of a 64-wide skin, at whatever resolution the texture has.
    img {
      position: absolute;
      width: 800%;
      left: -100%;
      top: -100%;
    }
  }

  .details {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }

  .heading {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 8px;
  }

  .name {
    font-size: 14px;
    font-weight: 600;
    color: var(--targethud-text-color);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .health {
    font-size: 13px;
    font-weight: 600;
    font-variant-numeric: tabular-nums;
    color: var(--targethud-health-color);
  }

  .items {
    display: flex;
    align-items: center;
    gap: 2px;
    height: 26px;
    margin-left: -2px;
  }

  .unarmored {
    padding-left: 2px;
    font-size: 11px;
    color: var(--targethud-text-dimmed-color);
  }
</style>
