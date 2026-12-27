<script>
    import { onMount } from "svelte";
    import { freezing, resting } from "../../freezer.js";
    import SevenSegment from "./SevenSegment.svelte";

    // °C
    const HOLD = -24.5;
    const SHOCK = -40;
    const WOBBLE = 0.2;
    const TICK = 80;

    let temperature = HOLD;
    let wobble = 0;
    let nextWobble = 0;

    function tick() {
        if ($resting) return;

        const now = performance.now();
        if (now >= nextWobble) {
            wobble = (Math.random() * 2 - 1) * WOBBLE;
            nextWobble = now + 900 + Math.random() * 1100;
        }

        const target = $freezing ? SHOCK : HOLD + wobble;
        // The compressor pulls down hard, the chamber warms back slowly, and the sensor noise is quick.
        const rate = $freezing ? 0.85 : temperature < HOLD - WOBBLE * 2 ? 0.3 : 1.6;
        temperature += (target - temperature) * (1 - Math.exp(-rate * TICK / 1000));

        if ($freezing && temperature - SHOCK < 0.05) temperature = SHOCK;
    }

    onMount(() => {
        const interval = setInterval(tick, TICK);
        return () => clearInterval(interval);
    });

    $: reading = temperature.toFixed(1);
    // 0 at the holding temperature, 1 in deep shock freeze.
    // Follows the reading, not the raw value, so the gauge repaints only when a digit changes.
    $: depth = Math.min(1, Math.max(0, (HOLD - Number(reading)) / (HOLD - SHOCK)));
</script>

<div
    class="thermometer frosted-glass"
    class:freezing={$freezing}
    role="status"
    aria-label="Freezer temperature {reading} °C{$freezing ? ', freezing' : ''}"
>
    <div class="gauge" aria-hidden="true">
        <div class="mercury" style:height="{28 + depth * 72}%"></div>
    </div>

    <div class="readout">
        <div class="temperature">
            <div class="digits"><SevenSegment text={reading} /></div>
            <span class="unit">°C</span>
        </div>
        <div class="state">
            <span class="lamp"></span>
            <span class="label">{$freezing ? "FREEZING..." : "CRYO HOLD"}</span>
        </div>
    </div>
</div>

<style>
    .thermometer {
        flex: none;
        display: flex;
        align-items: center;
        gap: 10px;
        height: 50px;
        padding: 0 14px 0 10px;
        border-radius: 8px;
        background:
            linear-gradient(180deg, rgba(0, 229, 255, 0.06), transparent 55%),
            rgba(4, 12, 24, 0.78);
        transition: border-color 1.2s ease, box-shadow 1.2s ease;
    }

    .thermometer.freezing {
        border-color: rgba(0, 229, 255, 0.75);
        box-shadow: var(--glass-shadow), 0 0 22px rgba(0, 229, 255, 0.35), inset 0 0 14px rgba(0, 229, 255, 0.14);
    }

    /* A slim bar that fills as the chamber gets colder. */
    .gauge {
        position: relative;
        width: 5px;
        height: 32px;
        border-radius: 3px;
        background: rgba(125, 211, 252, 0.12);
        overflow: hidden;
    }

    .mercury {
        position: absolute;
        left: 0;
        right: 0;
        bottom: 0;
        border-radius: 3px;
        background: linear-gradient(to top, var(--ice-cyan-deep), var(--ice-cyan) 70%, var(--ice-white));
        box-shadow: 0 0 8px rgba(0, 229, 255, 0.8);
        transition: height 0.3s linear;
    }

    .readout {
        display: flex;
        flex-direction: column;
        gap: 4px;
    }

    .temperature {
        display: flex;
        align-items: flex-end;
        gap: 5px;
    }

    .digits {
        height: 20px;
    }

    .unit {
        color: var(--ice-cyan);
        font-size: 11px;
        font-weight: 600;
        line-height: 1;
        text-shadow: 0 0 6px rgba(0, 229, 255, 0.8);
    }

    .state {
        display: flex;
        align-items: center;
        gap: 5px;
        height: 8px;
        /* Wide enough for either label, so the top bar does not shift when the freeze starts. */
        min-width: 80px;
    }

    .lamp {
        width: 5px;
        height: 5px;
        border-radius: 50%;
        background: var(--ice-blue);
        opacity: 0.55;
    }

    .label {
        color: var(--ice-faint);
        font-size: 8px;
        font-weight: 600;
        letter-spacing: 1.6px;
        line-height: 1;
        white-space: nowrap;
    }

    .freezing .lamp {
        background: var(--ice-cyan);
        box-shadow: 0 0 8px var(--ice-cyan);
        animation: blink 0.9s ease-in-out infinite alternate;
    }

    .freezing .label {
        color: var(--ice-cyan);
        text-shadow: 0 0 8px rgba(0, 229, 255, 0.75);
        animation: blink 0.9s ease-in-out infinite alternate;
    }

    @keyframes blink {
        from {
            opacity: 1;
        }
        to {
            opacity: 0.35;
        }
    }
</style>
