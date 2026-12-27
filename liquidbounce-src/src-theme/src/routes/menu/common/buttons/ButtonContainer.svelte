<script lang="ts">
    export let vertical = false;
</script>

<div class="button-container" class:vertical>
    <slot />
</div>

<style lang="scss">

    .button-container {
      background-color: var(--menu-button-container-background-color);
      border: solid 1px var(--glass-border-color);
      padding: 8px 16px;
      width: max-content;
      border-radius: 18px;
      display: flex;
      column-gap: 8px;

      &.vertical {
        flex-direction: column;
        row-gap: 8px;
        padding: 16px 8px;
      }
    }
</style>
