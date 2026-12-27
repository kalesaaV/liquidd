<div class="logo">
    <img class="mark" src="img/logo.svg" alt="">
    <div class="wordmark">
        <span class="name">MOROZILKA</span>
        <span class="kind">CLIENT</span>
    </div>
</div>

<style>
    .logo {
        flex: none;
        display: flex;
        align-items: center;
        gap: 12px;
        height: 50px;
    }

    .mark {
        height: 50px;
        filter: drop-shadow(0 0 10px rgba(0, 229, 255, 0.45));
    }

    .wordmark {
        display: flex;
        flex-direction: column;
        gap: 3px;
        line-height: 1;
    }

    .name {
        font-size: 19px;
        font-weight: 600;
        letter-spacing: 3px;
        background: linear-gradient(180deg, var(--ice-white) 20%, var(--ice-blue) 100%);
        -webkit-background-clip: text;
        background-clip: text;
        color: transparent;
        filter: drop-shadow(0 0 8px rgba(125, 211, 252, 0.45));
    }

    .kind {
        color: var(--ice-cyan);
        font-size: 10px;
        font-weight: 600;
        letter-spacing: 7.5px;
    }
</style>
