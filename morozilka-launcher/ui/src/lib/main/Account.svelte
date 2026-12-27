<script>
    import { createEventDispatcher } from "svelte";
    import { _ } from "svelte-i18n";

    export let username;
    export let uuid;
    export let accountType;

    const dispatch = createEventDispatcher();
</script>

<div class="account frosted-glass">
    <object data="https://avatar.liquidbounce.net/avatar/{uuid}" type="image/png" class="avatar" aria-label="avatar">
        <img src="img/steve.png" alt=avatar class="avatar"/>
    </object>
    <div class="details">
        <div class="username">{username}</div>
        <div class="type">{accountType === "Offline" ? $_("account.offline") : accountType === "Premium" ? "Microsoft" : accountType}</div>
    </div>
    <button class="button-settings" type="button" on:click={() => dispatch("showSettings")} >
        <img class="icon" src="img/icon/icon-cog.svg" alt={$_("common.settings")}>
    </button>
</div>

<style>
    .account {
        display: grid;
        flex: none;
        grid-template-columns: max-content auto max-content;
        height: 50px;
        border-radius: 8px;
        padding: 8px 12px;
        gap: 8px;
        align-items: center;
        min-width: 190px;
        max-width: 230px;
    }

    .avatar {
        border-radius: 50%;
        height: 34px;
        width: 34px;
        overflow: hidden;
        box-shadow: 0 0 0 1px var(--glass-border), 0 0 10px rgba(0, 229, 255, 0.3);
    }

    .details {
        font-size: 11px;
        min-width: 0;
    }

    .details .username {
        color: var(--ice-white);
        font-weight: 600;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .details .type {
        color: var(--ice-blue);
        font-weight: 600;
    }

    .button-settings {
        background-color: transparent;
        border: none;
        display: flex;
        align-items: center;
        cursor: pointer;
        transition: ease transform .4s, ease filter .2s;
    }

    .button-settings:hover {
        transform: rotate(60deg);
        filter: drop-shadow(0 0 6px var(--ice-cyan));
    }
</style>