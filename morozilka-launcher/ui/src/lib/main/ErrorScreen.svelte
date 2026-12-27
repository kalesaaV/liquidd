<script>
    import VerticalFlexWrapper from "../common/VerticalFlexWrapper.svelte";
    import TitleBar from "../common/TitleBar.svelte";
    import { openUrl } from "@tauri-apps/plugin-opener";
    import ButtonCopyClipboard from "../common/ButtonCopyClipboard.svelte";
    import ButtonSetting from "../settings/ButtonSetting.svelte";
    import { _ } from "svelte-i18n";
    
    export let error = {
        message: null,
        error: null
    };
</script>

<VerticalFlexWrapper blur={false}>
    <TitleBar />

    <div class="error-container">
        <h1>{$_("errorScreen.title")}</h1>
        <p class="error-message">{error.message ?? $_("errorScreen.unknown")}</p>
        
        {#if error.error}
            <div class="error-details">
                <div class="error-header">
                    <h3>{$_("errorScreen.details")}</h3>
                    <div class="copy-button">
                        <ButtonCopyClipboard textToCopy={JSON.stringify(error)} iconOnly={true} />
                    </div>
                </div>
                <pre>{error.error}</pre>
            </div>
        {/if}

        <div class="help-buttons">
            <ButtonSetting text={$_("errorScreen.quickHelp")} on:click={() => openUrl('https://liquidbounce.net/docs/Tutorials/Fixing%20LiquidLauncher')}></ButtonSetting>
            <ButtonSetting text={$_("errorScreen.contactSupport")} kind="plain" on:click={() => openUrl('https://github.com/kalesaaV/liquidd/issues')}></ButtonSetting>
        </div>
    </div>
</VerticalFlexWrapper>

<style>
    .error-container {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 2rem;
        max-width: 800px;
        margin: 0 auto;
        color: var(--ice-white);
        flex: 1;
    }

    h1 {
        color: var(--thaw);
        font-size: 2.5rem;
        margin-bottom: 1rem;
    }

    .error-message {
        font-size: 1.2rem;
        margin-bottom: 2rem;
        text-align: center;
    }

    .error-details {
        background-color: var(--ice-inset-strong);
        border: 1px solid var(--glass-border);
        padding: 1rem;
        border-radius: 6px;
        width: 100%;
        margin-bottom: 2rem;
        max-height: 300px;
        overflow: auto;
    }

    .error-details pre {
        user-select: all;
    }

    .error-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 0.5rem;
    }
    
    .copy-button {
        flex-shrink: 0;
    }

    .error-details pre {
        white-space: pre-wrap;
        word-break: break-all;
    }

    .help-buttons {
        display: flex;
        gap: 1rem;
        margin-top: 1rem;
    }
</style>