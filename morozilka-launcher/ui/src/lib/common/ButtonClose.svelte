<script>
    import {exit} from "@tauri-apps/plugin-process";

    async function handleClick() {
        await exit(0);
    }
</script>

<button class="button-close" type="button" on:click={handleClick}>
    <img class="icon" src="img/icon/icon-button-close.svg" alt="close">
</button>

<style>
    .button-close {
        flex: none;
        border-radius: 50%;
        height: 48px;
        width: 48px;
        background-color: var(--ice-inset);
        border: solid 1px var(--glass-border);
        transition: ease background-color .2s, ease border-color .2s, ease box-shadow .2s;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
    }
    
    .button-close:hover {
        background-color: rgba(255, 92, 122, 0.18);
        border-color: var(--thaw);
        box-shadow: 0 0 16px rgba(255, 92, 122, 0.45);
    }
</style>