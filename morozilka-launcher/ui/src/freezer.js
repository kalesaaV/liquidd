import { derived, readable, writable } from "svelte/store";

/** Shock freeze: a game is downloading or starting. Frost, vapor and the thermometer follow it. */
export const freezing = writable(false);

/** Follows `options.launcher.soundEnabled`. */
export const soundEnabled = writable(true);

/**
 * Whether the user is at the launcher window. It starts out true and only turns false on a signal that they
 * left, because not every window manager reports focus for a window it has just opened.
 */
const attended = readable(true, set => {
    const leave = () => set(false);
    const enter = () => set(true);
    const visibility = () => set(!document.hidden && document.hasFocus());
    const pointerLeave = () => {
        if (!document.hasFocus()) set(false);
    };

    window.addEventListener("blur", leave);
    window.addEventListener("focus", enter);
    document.addEventListener("visibilitychange", visibility);
    document.documentElement.addEventListener("pointerenter", enter);
    document.documentElement.addEventListener("pointerleave", pointerLeave);

    return () => {
        window.removeEventListener("blur", leave);
        window.removeEventListener("focus", enter);
        document.removeEventListener("visibilitychange", visibility);
        document.documentElement.removeEventListener("pointerenter", enter);
        document.documentElement.removeEventListener("pointerleave", pointerLeave);
    };
});

/**
 * The ambient effects stand still while the launcher sits in the background, so that it leaves the processor
 * and the graphics card to the game. A shock freeze always plays.
 */
export const resting = derived([attended, freezing], ([$attended, $freezing]) => !$attended && !$freezing);
