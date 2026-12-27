<script>
    import { onMount } from "svelte";
    import { freezing } from "../../freezer.js";
    import { installClickSound } from "../../sound.js";
    import FreezerBackdrop from "../freezer/FreezerBackdrop.svelte";
    import FrostOverlay from "../freezer/FrostOverlay.svelte";

    onMount(installClickSound);
</script>

<!-- Windows 11 rounds the window itself -->
<div class="window" class:rounded={!navigator.platform.startsWith("Win")} class:freezing={$freezing}>
    <FreezerBackdrop />
    <div class="drag-area" data-tauri-drag-region></div>
    <slot />
    <FrostOverlay />
</div>

<style>
    .window {
        background:
            radial-gradient(120% 80% at 50% -10%, rgba(0, 180, 216, 0.16), transparent 60%),
            radial-gradient(90% 60% at 50% 115%, rgba(125, 211, 252, 0.12), transparent 65%),
            linear-gradient(165deg, var(--ice-deep) 0%, var(--ice-void) 70%);
        width: 100vw;
        height: 100vh;
        padding: 32px;
        overflow: hidden;
        /* Keeps the vapor and ice dust, which sit at a negative z-index, above this background. */
        isolation: isolate;
    }

    /* Same radius as CORNER_RADIUS in backdrop.rs. Paint containment clips the fixed overlays too. */
    .window.rounded {
        border-radius: 8px;
        contain: paint;
    }

    /* The icy edge of the chamber door, drawn above the overlays. */
    .window::after {
        content: "";
        position: fixed;
        inset: 0;
        border: 1px solid var(--glass-border);
        border-radius: inherit;
        box-shadow: inset 0 0 0 1px rgba(6, 11, 20, 0.6);
        pointer-events: none;
        z-index: 1003;
        transition: border-color 1.5s ease;
    }

    .window.freezing::after {
        border-color: rgba(165, 243, 252, 0.65);
    }

    .drag-area {
        position: fixed;
        top: 0;
        left: 0;
        width: calc(100vw - 150px);
        height: 100px;
        z-index: 100;
    }
</style>
