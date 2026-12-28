import {type Writable, writable} from "svelte/store";

export type ClickGuiStyle = "Dropdown" | "Modern" | "Compact";

export const os: Writable<string | null> = writable<string | null>(null);

export const scaleFactor: Writable<number> = writable(2);

export const style: Writable<ClickGuiStyle> = writable("Modern");

export const searchAutoFocus: Writable<boolean> = writable(true);

export const darken = writable(true);

export const snowfall: Writable<boolean> = writable(false);

export const openings: Writable<number> = writable(0);
