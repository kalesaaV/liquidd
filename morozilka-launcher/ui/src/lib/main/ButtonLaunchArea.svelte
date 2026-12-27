<script>
    import { createEventDispatcher } from "svelte";

    export let text;
    /** `cryo` is the launch switch, `thaw` stops a game, `plain` sits next to one of them. */
    export let kind = "cryo";
    export let disabled = false;

    const dispatch = createEventDispatcher();
</script>

<button
        class="button {kind}"
        type="button"
        disabled={disabled}
        on:click={e => dispatch("click", e)}
>
    {#if kind === "cryo"}
        <!-- A crust of ice over the switch: it cracks and melts off under the cursor. -->
        <span class="ice" aria-hidden="true"></span>
        <svg class="cracks" viewBox="0 0 250 58" preserveAspectRatio="none" aria-hidden="true">
            <path pathLength="1" d="M0 20 28 26 47 14 74 30 96 22 121 37 150 25 171 33 198 18 224 29 250 21" />
            <path pathLength="1" d="M74 30 66 47 79 58" />
            <path pathLength="1" d="M121 37 131 49 124 58" />
            <path pathLength="1" d="M150 25 158 10 149 0" />
            <path pathLength="1" d="M47 14 39 0" />
            <path pathLength="1" d="M198 18 207 7 201 0" />
            <path pathLength="1" d="M171 33 183 45 178 58" />
        </svg>
        <span class="drip" aria-hidden="true"></span>
        <span class="drip" aria-hidden="true"></span>
        <span class="drip" aria-hidden="true"></span>
        <svg class="switch" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M12 2v20M3.3 7l17.4 10M3.3 17 20.7 7" />
            <path d="M9 4.5 12 7l3-2.5M9 19.5l3-2.5 3 2.5" />
        </svg>
    {/if}
    <span class="text">{text}</span>
</button>

<style>
    .button {
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
        width: 100%;
        padding: 14px 16px;
        border: 1px solid var(--glass-border);
        border-radius: 8px;
        background: var(--ice-inset);
        color: var(--ice-white);
        font-family: "Inter", sans-serif;
        font-size: 14px;
        font-weight: 600;
        cursor: pointer;
        overflow: hidden;
        transition: ease background-color .2s, ease border-color .2s, ease box-shadow .25s, ease transform .15s;
    }

    .button.plain:hover {
        background: rgba(125, 211, 252, 0.16);
        border-color: var(--ice-blue);
    }

    .button.thaw {
        background: linear-gradient(135deg, var(--thaw-deep), var(--thaw));
        border-color: rgba(255, 180, 195, 0.55);
        box-shadow: 0 0 18px rgba(255, 92, 122, 0.35);
    }

    .button.thaw:hover {
        box-shadow: 0 0 26px rgba(255, 92, 122, 0.6);
    }

    /* The massive cryo switch. */
    .button.cryo {
        min-height: 58px;
        border: 1px solid rgba(240, 249, 255, 0.7);
        border-radius: 10px;
        background: var(--cryo-gradient);
        color: var(--ice-ink);
        font-size: 16px;
        letter-spacing: 3px;
        text-transform: uppercase;
        box-shadow:
            0 0 22px rgba(0, 229, 255, 0.55),
            0 0 60px rgba(0, 180, 216, 0.3),
            inset 0 2px 0 rgba(240, 249, 255, 0.65),
            inset 0 -8px 14px rgba(0, 96, 128, 0.45);
    }

    .button.cryo:hover {
        box-shadow:
            0 0 30px rgba(0, 229, 255, 0.85),
            0 0 90px rgba(0, 180, 216, 0.45),
            inset 0 2px 0 rgba(240, 249, 255, 0.8),
            inset 0 -8px 14px rgba(0, 96, 128, 0.35);
    }

    .button.cryo:active {
        transform: translateY(2px) scale(0.99);
    }

    .text,
    .switch {
        position: relative;
        z-index: 2;
    }

    .text {
        min-width: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .switch {
        flex: none;
        width: 22px;
        height: 22px;
        fill: none;
        stroke: currentColor;
        stroke-width: 1.8;
        stroke-linecap: round;
        stroke-linejoin: round;
        transition: transform 0.9s ease;
    }

    .button.cryo:hover .switch {
        transform: rotate(60deg);
    }

    .ice {
        position: absolute;
        inset: 0;
        z-index: 1;
        background:
            radial-gradient(120% 90% at 15% 0%, rgba(240, 249, 255, 0.75), transparent 55%),
            radial-gradient(90% 80% at 90% 10%, rgba(240, 249, 255, 0.5), transparent 60%),
            linear-gradient(180deg, rgba(240, 249, 255, 0.4), rgba(240, 249, 255, 0.05) 70%);
        transition: opacity 1.1s ease 0.45s, transform 1.3s ease 0.45s;
    }

    /* Melts: the crust thins out and slides down the switch. */
    .button.cryo:hover .ice {
        opacity: 0;
        transform: translateY(45%) scaleY(0.6);
    }

    .cracks {
        position: absolute;
        inset: 0;
        z-index: 1;
        width: 100%;
        height: 100%;
        fill: none;
        stroke: rgba(240, 249, 255, 0.95);
        stroke-width: 1.4;
        stroke-linejoin: bevel;
        filter: drop-shadow(0 1px 0 rgba(0, 72, 100, 0.55));
    }

    .cracks path {
        stroke-dasharray: 1;
        stroke-dashoffset: 1;
    }

    /*
     * Cracks: a fracture runs across, then splinters off; it fades as the ice melts.
     * Only the way in is animated: once the cursor leaves, the crust freezes over again without a crack.
     */
    .button.cryo:hover .cracks {
        opacity: 0;
        transition: opacity 0.9s ease 0.9s;
    }

    .button.cryo:hover .cracks path {
        stroke-dashoffset: 0;
        transition: stroke-dashoffset 0.22s ease-out;
    }

    .button.cryo:hover .cracks path:not(:first-child) {
        transition: stroke-dashoffset 0.16s ease-out 0.18s;
    }

    .drip {
        position: absolute;
        top: 0;
        z-index: 1;
        width: 3px;
        height: 14px;
        border-radius: 0 0 3px 3px;
        background: linear-gradient(to bottom, rgba(240, 249, 255, 0), rgba(240, 249, 255, 0.9));
        opacity: 0;
    }

    .drip:nth-of-type(2) {
        left: 22%;
        animation-delay: 0.5s;
    }

    .drip:nth-of-type(3) {
        left: 61%;
        animation-delay: 0.85s;
    }

    .drip:nth-of-type(4) {
        left: 84%;
        animation-delay: 0.65s;
    }

    .button.cryo:hover .drip {
        animation-name: drip;
        animation-duration: 1.1s;
        animation-timing-function: ease-in;
        animation-iteration-count: infinite;
    }

    @keyframes drip {
        0% {
            transform: translateY(-14px);
            opacity: 0;
        }
        25% {
            opacity: 0.9;
        }
        100% {
            transform: translateY(64px);
            opacity: 0;
        }
    }

    .button:disabled {
        cursor: not-allowed;
        filter: saturate(0.35) brightness(0.8);
        box-shadow: none;
    }

    /* A frozen switch keeps its ice. */
    .button.cryo:disabled .ice,
    .button.cryo:disabled .cracks {
        opacity: 1;
        transform: none;
    }

    .button.cryo:disabled .cracks path {
        stroke-dashoffset: 1;
    }

    .button.cryo:disabled .drip {
        animation: none;
    }

    .button.cryo:disabled .switch {
        transform: none;
    }

    @media (prefers-reduced-motion: reduce) {
        .ice,
        .cracks,
        .cracks path,
        .switch {
            transition-duration: 0s !important;
            transition-delay: 0s !important;
        }

        .button.cryo:hover .drip {
            animation: none;
        }
    }
</style>
