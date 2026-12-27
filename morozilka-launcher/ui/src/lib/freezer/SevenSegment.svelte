<script>
    /** Digits, `-` and `.`; any other character is a blank cell. */
    export let text;

    //  a
    // f b
    //  g
    // e c
    //  d
    const SHAPES = {
        a: "4,2 16,2 18,4 16,6 4,6 2,4",
        b: "18,5 20,7 20,15 18,17 16,15 16,7",
        c: "18,19 20,21 20,29 18,31 16,29 16,21",
        d: "4,30 16,30 18,32 16,34 4,34 2,32",
        e: "2,19 4,21 4,29 2,31 0,29 0,21",
        f: "2,5 4,7 4,15 2,17 0,15 0,7",
        g: "4,16 16,16 18,18 16,20 4,20 2,18",
    };

    const LIT = {
        "0": "abcdef",
        "1": "bc",
        "2": "abged",
        "3": "abgcd",
        "4": "fgbc",
        "5": "afgcd",
        "6": "afgecd",
        "7": "abc",
        "8": "abcdefg",
        "9": "abfgcd",
        "-": "g",
    };

    $: cells = [...text];
</script>

<span class="display" aria-hidden="true">
    {#each cells as cell}
        {#if cell === "."}
            <svg class="point" viewBox="0 0 6 36"><circle cx="3" cy="32" r="2.4" /></svg>
        {:else}
            <svg class="digit" viewBox="-1 0 22 36">
                {#each Object.entries(SHAPES) as [segment, points]}
                    <polygon {points} class:lit={LIT[cell]?.includes(segment)} />
                {/each}
            </svg>
        {/if}
    {/each}
</span>

<style>
    .display {
        display: inline-flex;
        align-items: stretch;
        gap: 2px;
        height: 100%;
        transform: skewX(-6deg);
    }

    svg {
        height: 100%;
        fill: var(--ice-cyan);
        overflow: visible;
    }

    /* Unlit segments stay faintly visible, as on a real LED display. */
    polygon {
        fill-opacity: 0.09;
        transition: fill-opacity 0.08s linear;
    }

    polygon.lit,
    circle {
        fill-opacity: 1;
        filter: drop-shadow(0 0 3px rgba(0, 229, 255, 0.85));
    }
</style>
