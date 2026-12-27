<script>
    import TitleBar from "../common/TitleBar.svelte";
    import StatusBar from "./statusbar/StatusBar.svelte";
    import TextStatus from "./statusbar/TextStatus.svelte";
    import ProgressStatus from "./statusbar/ProgressStatus.svelte";
    import Account from "./Account.svelte";
    import {_} from "svelte-i18n";

    export let account;
    export let running;
    export let progressState;
</script>

<TitleBar>
    <StatusBar>
        {#if !running}
            <TextStatus
                    text={$_("main.welcome", { values: { name: account?.name } })}
            />
        {:else}
            <ProgressStatus {...progressState} />
        {/if}
    </StatusBar>
    <Account
            slot="end"
            username={account?.name}
            uuid={account?.id}
            accountType={account?.type}
            on:showSettings
    />
</TitleBar>
