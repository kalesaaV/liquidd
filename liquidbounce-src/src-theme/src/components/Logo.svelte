<script lang="ts">
    let {size = 34, stacked = false}: {
        size?: number;
        stacked?: boolean;
    } = $props();
</script>

<div class="logo" class:stacked style="--size: {size}px">
    <img src="img/logo.svg" alt="">
    <div class="name">
        <span>Morozilka</span>
        <span class="client">Client</span>
    </div>
</div>

<style lang="scss">
  .logo {
    display: flex;
    align-items: center;
    gap: calc(var(--size) * 0.3);

    img {
      width: var(--size);
      height: var(--size);
      filter: drop-shadow(0 0 calc(var(--size) * 0.18) var(--cryo-glow-color));
    }
  }

  .name {
    display: flex;
    flex-direction: column;
    line-height: 1.15;
    font-size: calc(var(--size) * 0.44);
    font-weight: 600;
    color: var(--text-color);
  }

  .client {
    font-size: 0.68em;
    font-weight: 500;
    letter-spacing: 0.24em;
    text-transform: uppercase;
    color: var(--accent-color);
  }

  .stacked {
    flex-direction: column;
    gap: calc(var(--size) * 0.12);

    .name {
      align-items: center;
      font-size: calc(var(--size) * 0.36);
      letter-spacing: 0.02em;
    }

    .client {
      font-size: 0.42em;
      letter-spacing: 0.62em;
      margin-right: -0.62em;
    }
  }
</style>
