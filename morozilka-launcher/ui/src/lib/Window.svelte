<script>
    import {invoke} from "@tauri-apps/api/core";
    import {exit} from "@tauri-apps/plugin-process";
    import {onMount} from "svelte";
    import {_} from "svelte-i18n";
    import {useLanguage} from "../i18n.js";
    import {soundEnabled} from "../freezer.js";
    import MainScreen from "./main/MainScreen.svelte";
    import LoginScreen from "./login/LoginScreen.svelte";
    import LoadingScreen from "./main/LoadingScreen.svelte";
    import ErrorScreen from "./main/ErrorScreen.svelte";
    import NonSecureConnectionScreen from "./main/NonSecureConnectionScreen.svelte";
    import WindowFrame from "./common/WindowFrame.svelte";

    let loading = true;
    let error = null;
    let options = null;
    let client = null;
    let systemLocale = null;

    $: if (options) useLanguage(options.launcher.language ?? systemLocale);
    $: if (options) soundEnabled.set(options.launcher.soundEnabled ?? true);

    // Asks if the user allows non-secure connections
    let allowNonSecure = false;

    async function setupOptions() {
        try {
            const [loaded, system] = await Promise.all([invoke("get_options"), invoke("sys_locale")]);
            systemLocale = system;
            options = {
                store: async function () {
                    console.debug("Storing options...", options);
                    try {
                        await invoke("store_options", {options});
                    } catch (error) {
                        console.error("Failed to store options:", error);
                        throw error;
                    }
                },
                ...loaded
            };
            console.debug("Options loaded:", options);
        } catch (e) {
            console.error("Failed to load options:", e);

            error = {
                message: $_("errors.options"),
                error: e
            };
        }
    }

    async function setupClient() {
        try {
            client = await invoke("setup_client", {
                sessionToken: options.launcher.sessionToken
            });
            console.info("API Client has been set up", client);
        } catch (e) {
            console.error("Failed to set up API client:", e);
            error = {
                message: $_("errors.api"),
                error: e
            };
        }
    }

    async function checkSystem() {
        try {
            await invoke("check_system");
        } catch (e) {
            // We want to continue allowing the user to use the launcher even 
            // if the system check fails
            alert($_("errors.system", { values: { error: `${e}` } }));
        }
    }

    onMount(async () => {
        await setupOptions();
        await Promise.all([setupClient(), checkSystem()]);
        loading = false;
    });
</script>

<WindowFrame>
    {#if error}
        <ErrorScreen {error} />
    {:else if loading || !client}
        <LoadingScreen />
    {:else if client && !client.is_secure && !allowNonSecure}
        <NonSecureConnectionScreen
            on:allowNonSecure={() => {
                allowNonSecure = true;
            }}
            on:cancel={async () => {
                await exit(0);
            }}
        />
    {:else if options}
        {#if options.start.account}
            <MainScreen {client} bind:options bind:error />
        {:else}
            <LoginScreen bind:options />
        {/if}
    {/if}
</WindowFrame>
