<script lang="ts">
    import {fly, scale} from "svelte/transition";
    import {
        exitClient,
        openLink,
        openScreen,
        toggleBackgroundShaderEnabled,
        toggleBasicMode
    } from "../../../integration/rest";
    import Logo from "../../../components/Logo.svelte";
    import ButtonContainer from "../common/buttons/ButtonContainer.svelte";
    import IconButton from "../common/buttons/IconButton.svelte";
    import {prefetchServers} from "../multiplayer/server_store";
    import TitleButton from "./TitleButton.svelte";
</script>

<div class="title-screen">
    <div class="logo" in:scale|global={{duration: 420, start: 0.9}}>
        <Logo size={164} stacked/>
    </div>

    <div class="buttons">
        <TitleButton title="Singleplayer" icon="singleplayer" index={0} onclick={() => openScreen("singleplayer")}/>
        <TitleButton
                title="Multiplayer"
                icon="multiplayer"
                index={1}
                onclick={() => openScreen("multiplayer")}
                onmouseenter={prefetchServers}
        />
        <div class="pair">
            <TitleButton title="Options" icon="options" index={2} compact onclick={() => openScreen("options")}/>
            <TitleButton title="Exit" icon="exit" index={3} compact onclick={exitClient}/>
        </div>
    </div>

    <div class="shortcuts" in:fly|global={{duration: 320, y: 18, delay: 260}}>
        <ButtonContainer>
            <IconButton title="Click GUI" icon="clickgui" on:click={() => openScreen("clickgui")}/>
            <IconButton title="Proxy Manager" icon="proxymanager" on:click={() => openScreen("proxymanager")}/>
            <IconButton title="Realms" icon="realms" on:click={() => openScreen("multiplayer_realms")}/>
            <IconButton title="Basic Mode" icon="eye" on:click={toggleBasicMode}/>
            <IconButton title="Toggle Shader" icon="change-background" on:click={toggleBackgroundShaderEnabled}/>
        </ButtonContainer>
    </div>

    <button class="credit" onclick={() => openLink("MAINTAINER_GITHUB")}>
        Based on LiquidBounce by CCBlueX, GPL-3.0
    </button>
</div>

<style lang="scss">
  .title-screen {
    position: relative;
    display: flex;
    flex: 1;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding-bottom: 90px;
  }

  .logo {
    margin-bottom: 52px;
  }

  .buttons {
    display: flex;
    flex-direction: column;
    gap: 14px;
    width: 460px;
  }

  .pair {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }

  .shortcuts {
    margin-top: 26px;
  }

  .credit {
    position: absolute;
    left: 50%;
    bottom: 0;
    padding: 0;
    transform: translateX(-50%);
    border: none;
    background: none;
    font-family: "Inter", sans-serif;
    font-size: 16px;
    color: var(--menu-text-dimmed-color);
    opacity: 0.7;
    cursor: pointer;
    transition: opacity 0.2s ease;

    &:hover {
      opacity: 1;
    }
  }
</style>
