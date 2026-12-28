<script lang="ts">
    let {query = $bindable(), input = $bindable(), onkeydown}: {
        query: string;
        input: HTMLInputElement | undefined;
        onkeydown: (event: KeyboardEvent) => void;
    } = $props();
</script>

<label class="search">
    <img src="img/menu/icon-search.svg" alt="">
    <input
            type="text"
            placeholder="Search"
            spellcheck="false"
            bind:value={query}
            bind:this={input}
            {onkeydown}
    >
</label>

<style lang="scss">
  .search {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 0 10px;
    border: solid 1px var(--glass-divider-color);
    border-radius: 10px;
    background-color: var(--clickgui-input-background-color);
    transition: border-color 0.25s var(--ease-out-cubic), box-shadow 0.25s var(--ease-out-cubic);

    &:focus-within {
      border-color: var(--accent-color);
      box-shadow: 0 0 10px var(--accent-subtle-background-color);
    }

    img {
      width: 12px;
      height: 12px;
      opacity: 0.7;
    }

    input {
      flex: 1;
      min-width: 0;
      padding: 8px 0;
      border: none;
      background-color: transparent;
      font-family: "Inter", sans-serif;
      font-size: 12px;
      color: var(--clickgui-text-color);

      &::placeholder {
        color: var(--clickgui-text-dimmed-color);
      }
    }
  }
</style>
