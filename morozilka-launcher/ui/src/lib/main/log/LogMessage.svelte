<script>
    export let line;
    export let pattern = null;

    $: message = line.kind === "event" ? line.message : line.text;
    // `pattern` has one group, so `split` puts the matches at the odd indices.
    $: parts = pattern ? message.split(pattern) : [message];
</script>

<div class="line {line.level?.toLowerCase() ?? ''}">
    {#if line.kind !== "text"}
        <span class="time">{line.time ?? ""}</span>
        <span class="level">{line.level}</span>
        {#if line.kind === "launcher"}
            <span class="source launcher">Launcher</span>
        {:else}
            <span class="source" title={line.thread}>{line.thread}</span>
        {/if}
    {/if}
    <pre class="message" class:frame={line.isFrame}>{#if line.logger}<span class="logger">[{line.logger}] </span>{/if}{#each parts as part, i}{#if i % 2}<mark>{part}</mark>{:else}{part}{/if}{/each}</pre>
</div>

<style>
    .line {
        display: grid;
        grid-template-columns: 8ch 5ch 14ch 1fr;
        column-gap: 1.5ch;
        padding: 1px 0;
        font-family: monospace;
        font-size: 13px;
        line-height: 1.45;
        color: var(--ice-white);
        user-select: text;
    }

    .time, .source, .logger {
        color: var(--ice-faint);
    }

    .source {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .source.launcher {
        color: var(--ice-cyan);
    }

    .level {
        font-weight: 600;
    }

    .message {
        grid-column: 4;
        font: inherit;
        white-space: pre-wrap;
        overflow-wrap: anywhere;
        tab-size: 4;
    }

    .message.frame {
        color: var(--ice-faint);
        word-break: break-all;
    }

    .info .level {
        color: var(--mint);
    }

    .warn .level {
        color: var(--amber);
    }

    .error .level, .fatal .level, .error .message, .fatal .message {
        color: var(--thaw);
    }

    .debug .level, .trace .level, .debug .message, .trace .message {
        color: var(--ice-faint);
    }

    mark {
        color: inherit;
        background-color: rgba(0, 229, 255, 0.35);
        border-radius: 2px;
    }
</style>
