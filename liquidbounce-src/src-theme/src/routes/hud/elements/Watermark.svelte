<script lang="ts">
    import {onMount} from "svelte";
    import Thermometer from "../../../components/freezer/Thermometer.svelte";
    import {getClientInfo, getPlayerData} from "../../../integration/rest";
    import {listen} from "../../../integration/ws";
    import type {PlayerData} from "../../../integration/types";

    let username = $state("");
    let ping = $state(0);
    let fps = $state(0);

    function updatePlayerData(playerData: PlayerData) {
        username = playerData.username;
        ping = playerData.ping;
    }

    listen("clientPlayerData", event => updatePlayerData(event.playerData));
    listen("fps", event => fps = event.fps);

    onMount(async () => {
        fps = (await getClientInfo()).fps;
        updatePlayerData(await getPlayerData());
    });
</script>

<div class="watermark">
    <img src="img/logo.svg" alt="">
    <span class="brand">Morozilka <span>Client</span></span>
    <span class="cell">{username}</span>
    <span class="cell"><b>{fps}</b> FPS</span>
    <span class="cell"><b>{ping}</b> ms</span>
    <span class="cell"><Thermometer/></span>
</div>

<style lang="scss">
  @use "../../../freezer" as *;

  .watermark {
    @include glass(17px);
    display: flex;
    align-items: center;
    height: 34px;
    width: max-content;
    padding: 0 13px 0 6px;
    font-size: 13px;
    font-weight: 500;
    color: var(--watermark-text-color);

    img {
      width: 24px;
      height: 24px;
    }
  }

  .brand {
    margin-left: 7px;
    font-weight: 600;

    span {
      color: var(--watermark-accent-color);
    }
  }

  .cell {
    display: flex;
    align-items: center;
    gap: 4px;
    white-space: nowrap;
    color: var(--watermark-text-dimmed-color);

    &::before {
      content: "";
      width: 1px;
      height: 14px;
      margin: 0 7px 0 11px;
      background-color: var(--watermark-divider-color);
    }

    b {
      font-weight: 600;
      font-variant-numeric: tabular-nums;
      color: var(--watermark-text-color);
    }
  }
</style>
