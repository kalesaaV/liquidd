<script>
    export let text;
</script>

<div class="text-status">{text}</div>

<style>
    .text-status {
        color: var(--ice-white);
        display: flex;
        align-items: center;
        max-width: calc(100% - 24px);
        margin: 0 auto;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        border-bottom: solid 2px var(--ice-cyan);
        box-shadow: 0 10px 14px -12px var(--ice-cyan);
    }
</style>
