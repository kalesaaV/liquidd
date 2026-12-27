import {cubicOut} from "svelte/easing";
import {tweened} from "svelte/motion";
import {listenAlways} from "../../integration/ws";

const IDLE_TEMPERATURE = -24.5;
const COMBAT_TEMPERATURE = -40;

export const temperature = tweened(IDLE_TEMPERATURE, {duration: 2400, easing: cubicOut});

export function coldness(value: number): number {
    return (IDLE_TEMPERATURE - value) / (IDLE_TEMPERATURE - COMBAT_TEMPERATURE);
}

listenAlways("combatStateChange", event => {
    temperature.set(event.inCombat ? COMBAT_TEMPERATURE : IDLE_TEMPERATURE);
});
