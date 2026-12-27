<script>
    import Logo from "./Logo.svelte";
    import ButtonClose from "./ButtonClose.svelte";
    import Thermometer from "../freezer/Thermometer.svelte";
</script>

<div class="title-bar">
    <Logo />
    <div class="center">
        <slot />
    </div>
    <Thermometer />
    <slot name="end" />
    <ButtonClose />
</div>

<style>
    .title-bar {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-bottom: 26px;
    }

    .center {
        flex: 1;
        min-width: 0;
        display: flex;
    }
</style>
