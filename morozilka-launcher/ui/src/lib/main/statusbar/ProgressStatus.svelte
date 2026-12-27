<script>
    import {_, number} from "svelte-i18n";

    export let value;
    export let max;
    export let label = null;
    export let speed = 0;

    const UNITS = ["B/s", "KB/s", "MB/s", "GB/s"];

    function formatSpeed(bytesPerSecond) {
        let size = bytesPerSecond;
        let unit = 0;

        while (size >= 1024 && unit < UNITS.length - 1) {
            size /= 1024;
            unit++;
        }

        const digits = unit > 0 && size < 100 ? 1 : 0;
        return `${$number(size, { minimumFractionDigits: digits, maximumFractionDigits: digits })} ${UNITS[unit]}`;
    }

    // Nothing to measure yet: the nitrogen sloshes through the tube.
    $: pending = !(max > 0);
    $: filled = pending ? 0 : Math.min(1, Math.max(0, value / max));
</script>

<div class="wrapper">
    <div class="labels">
        <div class="text">{label ? $_(`progress.${label.key}`, { values: label.values }) : ""}</div>
        {#if speed > 0}
            <div class="figure">{formatSpeed(speed)}</div>
        {/if}
        {#if !pending}
            <div class="figure percent">{$number(filled, { style: "percent" })}</div>
        {/if}
    </div>

    <!-- A cryogenic line that fills with glowing liquid nitrogen. -->
    <div
        class="tube"
        class:pending
        role="progressbar"
        aria-valuemin="0"
        aria-valuemax={pending ? undefined : max}
        aria-valuenow={pending ? undefined : value}
    >
        <div class="nitrogen" style:width={pending ? null : `${filled * 100}%`}>
            <span class="flow"></span>
            <span class="bubble"></span>
            <span class="bubble"></span>
            <span class="bubble"></span>
        </div>
        <span class="shine"></span>
    </div>
</div>

<style>
    .wrapper {
        width: 100%;
        height: 100%;
        padding: 7px 16px 9px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        min-width: 0;
    }

    .labels {
        color: var(--ice-white);
        display: flex;
        align-items: center;
        gap: 14px;
        font-size: 12px;
        line-height: 16px;
    }

    .text {
        flex: 1;
        min-width: 0;
        text-overflow: ellipsis;
        overflow: hidden;
        white-space: nowrap;
    }

    .figure {
        flex: none;
        color: var(--ice-blue);
        font-variant-numeric: tabular-nums;
    }

    .figure.percent {
        color: var(--ice-cyan);
        font-weight: 600;
        text-shadow: 0 0 8px rgba(0, 229, 255, 0.6);
    }

    /* The glass wall of the line, capped with a fitting on each end. */
    .tube {
        position: relative;
        height: 12px;
        border-radius: 6px;
        border: 1px solid rgba(165, 243, 252, 0.4);
        border-left: 4px solid rgba(125, 211, 252, 0.75);
        border-right: 4px solid rgba(125, 211, 252, 0.75);
        background: linear-gradient(180deg, rgba(2, 8, 20, 0.9), rgba(13, 25, 45, 0.7));
        box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.65), 0 0 10px rgba(0, 229, 255, 0.18);
        overflow: hidden;
    }

    .nitrogen {
        position: absolute;
        top: 0;
        left: 0;
        bottom: 0;
        min-width: 6px;
        border-radius: 0 5px 5px 0;
        background: linear-gradient(180deg, var(--ice-white) 0%, var(--ice-blue) 22%, var(--ice-cyan) 55%, var(--ice-cyan-deep) 100%);
        box-shadow: 0 0 12px rgba(0, 229, 255, 0.95), 0 0 26px rgba(0, 229, 255, 0.55);
        overflow: hidden;
        transition: width 0.3s ease-out;
    }

    /* The bright, boiling front of the liquid. */
    .nitrogen::after {
        content: "";
        position: absolute;
        top: 0;
        right: 0;
        bottom: 0;
        width: 14px;
        background: linear-gradient(to right, transparent, rgba(240, 249, 255, 0.95));
        animation: boil 0.9s ease-in-out infinite alternate;
    }

    .flow {
        position: absolute;
        top: 0;
        right: 0;
        bottom: 0;
        /* One step of the animation wider, so the stripes never run out. */
        left: -36px;
        background: repeating-linear-gradient(
            115deg,
            transparent 0,
            transparent 12px,
            rgba(240, 249, 255, 0.38) 12px,
            rgba(240, 249, 255, 0.38) 16px
        );
        animation: flow 1.1s linear infinite;
    }

    .bubble {
        position: absolute;
        top: 6px;
        left: 0;
        width: 3px;
        height: 3px;
        border-radius: 50%;
        background: var(--ice-white);
        opacity: 0;
        animation: bubble 2.2s linear infinite;
    }

    .bubble:nth-child(3) {
        top: 3px;
        animation-delay: -0.8s;
        animation-duration: 2.9s;
    }

    .bubble:nth-child(4) {
        top: 5px;
        animation-delay: -1.5s;
        animation-duration: 1.8s;
    }

    .shine {
        position: absolute;
        inset: 0;
        border-radius: inherit;
        background: linear-gradient(180deg, rgba(255, 255, 255, 0.32) 0%, rgba(255, 255, 255, 0.05) 38%, transparent 55%);
        pointer-events: none;
    }

    .pending .nitrogen {
        width: 34%;
        border-radius: 5px;
        animation: slosh 1.5s ease-in-out infinite alternate;
    }

    .pending .nitrogen::after {
        display: none;
    }

    /* Two stripes further: a stripe repeats every 16px along 115deg, which is 17.65px across. */
    @keyframes flow {
        from {
            transform: translateX(0);
        }
        to {
            transform: translateX(35.3px);
        }
    }

    @keyframes boil {
        from {
            opacity: 0.55;
        }
        to {
            opacity: 1;
        }
    }

    @keyframes bubble {
        0% {
            transform: translateX(0);
            opacity: 0;
        }
        15%, 80% {
            opacity: 0.85;
        }
        100% {
            transform: translateX(600px);
            opacity: 0;
        }
    }

    @keyframes slosh {
        from {
            transform: translateX(-12%);
        }
        to {
            transform: translateX(206%);
        }
    }
</style>
