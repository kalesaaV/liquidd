import { writable } from "svelte/store";

/** Shock freeze: a game is downloading or starting. Frost, vapor and the thermometer follow it. */
export const freezing = writable(false);

/** Follows `options.launcher.soundEnabled`. */
export const soundEnabled = writable(true);
