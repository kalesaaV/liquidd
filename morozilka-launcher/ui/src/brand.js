export const BRAND = "Morozilka Client";

/**
 * Names the client as Morozilka Client in text that arrives from the API it is built on,
 * such as changelogs and news.
 */
export function rebrand(text) {
    return typeof text === "string" ? text.replace(/Liquid(?:Bounce|Launcher)/g, BRAND) : text;
}
