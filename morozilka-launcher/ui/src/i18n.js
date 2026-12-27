import { addMessages, date, dictionary, init, locale } from "svelte-i18n";
import { derived, get, readable } from "svelte/store";
import metadata from "./locales/languages.json";

const catalogs = import.meta.glob(["./locales/*.json", "!./locales/languages.json"], { eager: true, import: "default" });

/** Every bundled language, named in itself, with Minecraft's code for it. */
export const bundled = Object.entries(metadata).map(([code, { name, minecraft }]) => ({ code, name, minecraft }));

export const english = bundled.find(language => language.code === "en");

/** The languages to offer. */
export const languages = readable(bundled);

for (const [code, { catalog }] of Object.entries(metadata)) {
    addMessages(code, catalogs[`./locales/${catalog ?? code}.json`]);
}
init({ fallbackLocale: "en", initialLocale: "en" });

// Picks the CJK glyph variants the language expects.
locale.subscribe(code => document.documentElement.lang = code);

/** The offered language for a BCP 47 tag such as `de-AT`, `nl-BE` or `zh-Hant-TW`, English for any other. */
export function matchLanguage(tag, codes) {
    const subtags = tag?.split(/[-_]/).map(subtag => subtag.toLowerCase()) ?? [];
    if (subtags[0] === "zh") {
        const traditional = subtags.some(subtag => ["hant", "tw", "hk", "mo"].includes(subtag));
        return traditional && codes.includes("zh-TW") ? "zh-TW" : "zh-CN";
    }
    return codes.find(code => code.toLowerCase() === subtags.join("-"))
        ?? codes.find(code => code.split("-")[0] === subtags[0])
        ?? "en";
}

/** Switches to the language closest to `tag`. */
export function useLanguage(tag) {
    const code = matchLanguage(tag, bundled.map(language => language.code));
    if (get(dictionary)[code]) locale.set(code);
}

/** `Sep 26`, with the year when it is not this one. */
export const shortDate = derived(date, format => value => {
    const day = new Date(value);
    return format(day, day.getFullYear() === new Date().getFullYear()
        ? { month: "short", day: "numeric" }
        : { month: "short", day: "numeric", year: "numeric" });
});
