<script>
    import {_} from "svelte-i18n";

    export let account;
</script>

<div class="client-account">
    <div class="stat">
        <div class="stat-title">{$_("settings.clientAccount.username")}</div>
        <div class="stat-value">{account.nickname}</div>
    </div>
    <div class="stat">
        <div class="stat-title">{$_("settings.clientAccount.donatorPerks")}</div>
        <div class="stat-value">
            {#if account.premium}
                <span style="color: var(--mint)">{$_("settings.clientAccount.active")}</span>
            {:else}
                <span style="color: var(--thaw)">{$_("settings.clientAccount.inactive")}</span>
            {/if}
        </div>
    </div>
</div>

<style>
    .stat {
        color: var(--ice-white);
        display: flex;
    }

    .stat-title {
        margin-right: 5px;
    }

    .stat-title::after {
        content: ":";
    }
</style>