<script>
    import {openUrl} from "@tauri-apps/plugin-opener";
    import {_, date as formatDate} from "svelte-i18n";
    import {rebrand} from "../../../brand.js";

    export let postUid;
    export let title;
    export let date;
    export let bannerText;
    export let bannerImageUrl;
    export let description;

    async function handleShowNews(e) {
        await openUrl("https://liquidbounce.net/blog/article/" + postUid);
    }
</script>

<div class="news">
    <div class="banner">
        <div class="banner-text">{rebrand(bannerText)}</div>
        <div class="background" style="background-image: linear-gradient(to bottom, transparent, rgba(6, 11, 20, 0.88)), url({bannerImageUrl});"></div>
    </div>
    <div class="content">
        <div class="title-date">
            <div class="title">{rebrand(title)}</div>
            <div class="date">{$formatDate(new Date(date), { year: "numeric", month: "numeric", day: "numeric" })}</div>
        </div>
        <div class="description">{rebrand(description)}</div>
        <button class="button-show-news" type="button" on:click={handleShowNews}>{$_("news.readMore")}</button>
    </div>
</div>

<style>
    .news {
        height: 170px;
        display: grid;
        grid-template-columns: 2fr 3fr;
        border: 1px solid var(--ice-line);
        border-radius: 12px;
        overflow: hidden;
        transition: ease border-color .2s, ease box-shadow .2s;
    }

    .news:hover {
        border-color: var(--glass-border);
        box-shadow: 0 0 18px rgba(0, 229, 255, 0.16);
    }

    .banner {
        background-size: cover;
        display: flex;
        align-items: center;
        justify-content: center;
        position: relative;
        overflow: hidden;
        /* Keeps the blurred picture, which sits at a negative z-index, inside the banner. */
        isolation: isolate;
    }

    .background {
        position: absolute;
        top: 0;
        left: 0;
        height: 100%;
        width: 100%;
        background-size: cover;
        background-position: center;
        filter: blur(2px);
        z-index: -1;
    }

    .banner-text {
        color: var(--ice-white);
        font-weight: 600;
        font-size: 20px;
        text-align: center;
        text-shadow: 0 0 14px rgba(0, 229, 255, 0.55);
    }

    .content {
        background-color: var(--ice-inset);
        padding: 10px;
        display: flex;
        flex-direction: column;
        row-gap: 5px;
        flex: 1;
        column-gap: 5px;
        overflow: hidden;
    }

    .content .title {
        color: var(--ice-white);
        font-weight: 600;
        font-size: 12px;
        margin-right: 5px;
    }

    .content .date {
        font-size: 10px;
        color: var(--ice-dim);
        text-align: right;
    }

    .content .description {
        font-size: 12px;
        color: var(--ice-dim);
        overflow: auto;
        flex: 1;
    }

    .content .button-show-news {
        flex: none;
        border: 1px solid var(--glass-border);
        background-color: rgba(0, 229, 255, 0.1);
        color: var(--ice-cyan);
        font-size: 12px;
        font-weight: 600;
        border-radius: 4px;
        height: 30px;
        transition: ease background .2s, ease color .2s, ease box-shadow .2s;
        padding: 0 10px;
        font-family: "Inter", sans-serif;
        cursor: pointer;
    }

    .content .button-show-news:hover {
        background: var(--cryo-gradient);
        color: var(--ice-ink);
        box-shadow: var(--cryo-glow);
    }

    .content .title-date {
        display: grid;
        grid-template-columns: 1fr max-content;
    }
</style>