<script lang="ts">
    let {active}: {
        active: boolean;
    } = $props();
</script>

<span class="toggle" class:active></span>

<style lang="scss">
  .toggle {
    display: block;
    flex: 0 0 auto;
    position: relative;
    width: 28px;
    height: 16px;
    border: solid 1px var(--cryo-tube-border-color);
    border-radius: 8px;
    background-color: var(--clickgui-switch-track-color);
    transition: background-color 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

    &::before {
      content: "";
      position: absolute;
      top: 2px;
      left: 2px;
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background-color: var(--clickgui-switch-thumb-color);
      transition: transform 0.25s cubic-bezier(0.34, 1.4, 0.5, 1), background-color 0.2s ease;
    }

    &.active {
      background-color: var(--clickgui-switch-track-active-color);
      border-color: var(--accent-color);
      box-shadow: 0 0 9px var(--cryo-glow-color);

      &::before {
        transform: translateX(12px);
        background-color: var(--clickgui-switch-thumb-active-color);
      }
    }
  }
</style>
