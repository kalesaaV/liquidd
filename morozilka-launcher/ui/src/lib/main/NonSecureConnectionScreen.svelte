<script>
    import {createEventDispatcher} from "svelte";
    import VerticalFlexWrapper from "../common/VerticalFlexWrapper.svelte";
    import TitleBar from "../common/TitleBar.svelte";
    import {openUrl} from "@tauri-apps/plugin-opener";
    import ButtonSetting from "../settings/ButtonSetting.svelte";
    import {_} from "svelte-i18n";

    const dispatch = createEventDispatcher();
    
    function handleAllowConnection() {
        dispatch("allowNonSecure");
    }
    
    function handleCancel() {
        dispatch("cancel");
    }
</script>

<VerticalFlexWrapper blur={false}>
    <TitleBar />

    <div class="warning-container">
        <h1>{$_("insecure.title")}</h1>
        <p class="warning-message">{$_("insecure.message")}</p>
        
        <div class="warning-details">
            <h3>{$_("insecure.risks")}</h3>
            <ul>
                <li>{$_("insecure.riskUnencrypted")}</li>
                <li>{$_("insecure.riskIntercepted")}</li>
                <li>{$_("insecure.riskCredentials")}</li>
            </ul>
            
            <h3 class="recommendation">{$_("insecure.recommendation")}</h3>
            <p>{$_("insecure.recommendationText")}</p>
        </div>

        <div class="action-buttons">
            <ButtonSetting text={$_("insecure.getWarp")} on:click={() => openUrl('https://1.1.1.1/')}></ButtonSetting>
            <ButtonSetting text={$_("insecure.allow")} kind="thaw" on:click={handleAllowConnection}></ButtonSetting>
            <ButtonSetting text={$_("common.cancel")} kind="plain" on:click={handleCancel}></ButtonSetting>
        </div>
    </div>
</VerticalFlexWrapper>

<style>
    .warning-container {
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
        color: var(--amber);
        font-size: 2.5rem;
        margin-bottom: 1rem;
    }

    .warning-message {
        font-size: 1.2rem;
        margin-bottom: 2rem;
        text-align: center;
    }

    .warning-details {
        background-color: var(--ice-inset-strong);
        border: 1px solid var(--glass-border);
        padding: 1.5rem;
        border-radius: 6px;
        width: 100%;
        margin-bottom: 2rem;
    }

    .warning-details h3 {
        margin-bottom: 0.75rem;
        color: var(--amber);
    }

    .warning-details ul {
        margin-left: 1.5rem;
        margin-bottom: 1.5rem;
    }

    .warning-details li {
        margin-bottom: 0.5rem;
    }

    .recommendation {
        margin-top: 1rem;
    }

    .action-buttons {
        display: flex;
        gap: 1rem;
        margin-top: 1rem;
    }
</style>
