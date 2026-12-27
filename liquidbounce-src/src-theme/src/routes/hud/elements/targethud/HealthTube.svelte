<script lang="ts">
    let {health, absorption, maxHealth}: {
        health: number;
        absorption: number;
        maxHealth: number;
    } = $props();

    const fill = $derived(Math.min(100, (health + absorption) / (maxHealth + absorption) * 100));
</script>

<div class="tube">
    <div class="frost" style="width: {fill}%"></div>
    <div class="nitrogen" class:absorption={absorption > 0} style="width: {fill}%"></div>
</div>

<style lang="scss">
  @use "../../../../freezer" as *;

  .tube {
    @include cryo-tube(10px);

    div {
      position: absolute;
      top: 1px;
      bottom: 1px;
      left: 1px;
      max-width: calc(100% - 2px);
      border-radius: 5px;
    }
  }

  .frost {
    background-color: var(--cryo-frost-trail-color);
    transition: width 0.7s cubic-bezier(0.4, 0, 0.2, 1) 0.35s;
  }

  .nitrogen {
    @include nitrogen;
    transition: width 0.25s ease-out;

    &.absorption {
      border-right: solid 2px var(--hotbar-absorption-color);
    }
  }
</style>
