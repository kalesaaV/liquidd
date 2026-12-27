<div class="wrapper frosted-glass">
    <slot />
</div>

<style>
    .wrapper {
        border-radius: 12px;
        flex: 1;
        display: grid;
        grid-template-columns: 250px auto;
        padding: 25px;
        column-gap: 30px;
        overflow: hidden;
    }
</style>
