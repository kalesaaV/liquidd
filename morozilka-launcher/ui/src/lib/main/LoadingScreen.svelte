<script>
    import VerticalFlexWrapper from "../common/VerticalFlexWrapper.svelte";
    import TitleBar from "../common/TitleBar.svelte";
</script>

<VerticalFlexWrapper blur={false}>
    <TitleBar />

    <!-- An ice crystal that turns while the chamber cools down. -->
    <div class="loading">
        <span class="ring"></span>
        <span class="ring"></span>
        <img class="crystal" src="img/logo.svg" alt="">
    </div>
</VerticalFlexWrapper>

<style>
    .loading {
        position: absolute;
        top: 50%;
        left: 50%;
        width: 120px;
        height: 120px;
        transform: translate(-50%, -50%);
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .crystal {
        height: 84px;
        filter: drop-shadow(0 0 18px rgba(0, 229, 255, 0.6));
        animation: breathe 2.4s ease-in-out infinite;
    }

    .ring {
        position: absolute;
        inset: 0;
        border: 1px solid var(--ice-cyan);
        border-radius: 50%;
        opacity: 0;
        animation: pulse 2.4s ease-out infinite;
    }

    .ring:nth-child(2) {
        animation-delay: 1.2s;
    }

    @keyframes breathe {
        0%, 100% {
            transform: scale(0.94) rotate(0deg);
        }
        50% {
            transform: scale(1.04) rotate(60deg);
        }
    }

    @keyframes pulse {
        0% {
            transform: scale(0.6);
            opacity: 0.8;
        }
        100% {
            transform: scale(1.5);
            opacity: 0;
        }
    }
</style>
