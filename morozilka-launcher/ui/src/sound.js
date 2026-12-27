import { get } from "svelte/store";
import { soundEnabled } from "./freezer.js";

// Every sound is synthesized with the Web Audio API, so the launcher ships no audio files.

const CLICKABLE = "button, select, a, label, [role='button'], input[type='checkbox'], input[type='radio']";
// A click on a label is followed by one on its input.
const CLICK_GAP = 60;

let context = null;
let output = null;
let noise = null;
let lastClick = 0;

function audio() {
    if (!get(soundEnabled)) return null;

    const AudioContext = window.AudioContext ?? window.webkitAudioContext;
    if (!AudioContext) return null;

    if (!context) {
        context = new AudioContext();

        const limiter = context.createDynamicsCompressor();
        limiter.threshold.value = -10;
        limiter.knee.value = 6;
        limiter.ratio.value = 8;
        output = context.createGain();
        output.gain.value = 0.6;
        output.connect(limiter).connect(context.destination);

        noise = context.createBuffer(1, context.sampleRate, context.sampleRate);
        const samples = noise.getChannelData(0);
        for (let i = 0; i < samples.length; i++) samples[i] = Math.random() * 2 - 1;
    }
    // Browsers hold a context until the first gesture.
    if (context.state === "suspended") context.resume();

    return context;
}

/** A sine that rings out, like a tapped ice crystal. */
function ping(at, frequency, level, decay) {
    const oscillator = context.createOscillator();
    const gain = context.createGain();

    oscillator.type = "sine";
    oscillator.frequency.setValueAtTime(frequency, at);
    gain.gain.setValueAtTime(0.0001, at);
    gain.gain.exponentialRampToValueAtTime(level, at + 0.003);
    gain.gain.exponentialRampToValueAtTime(0.0001, at + decay);

    oscillator.connect(gain).connect(output);
    oscillator.start(at);
    oscillator.stop(at + decay + 0.02);
}

/** Filtered noise: `shape` sets the filter, `envelope` the gain over time. */
function hiss(at, duration, shape, envelope) {
    const source = context.createBufferSource();
    const filter = context.createBiquadFilter();
    const gain = context.createGain();

    source.buffer = noise;
    source.loop = true;
    shape(filter);
    gain.gain.setValueAtTime(0.0001, at);
    envelope(gain.gain);

    source.connect(filter).connect(gain).connect(output);
    source.start(at);
    source.stop(at + duration);
}

const jitter = spread => 1 + (Math.random() - 0.5) * spread;

/** A light, glassy tick of ice. */
export function playClick() {
    if (!audio()) return;
    const now = context.currentTime;

    // Inharmonic partials are what makes it sound like ice and not like a beep.
    ping(now, 2093 * jitter(0.05), 0.26, 0.14);
    ping(now, 3322 * jitter(0.05), 0.16, 0.1);
    ping(now, 5587 * jitter(0.05), 0.1, 0.07);
    hiss(now, 0.04, filter => {
        filter.type = "highpass";
        filter.frequency.value = 6500;
    }, gain => {
        gain.exponentialRampToValueAtTime(0.12, now + 0.002);
        gain.exponentialRampToValueAtTime(0.0001, now + 0.03);
    });
}

/** Liquid nitrogen floods the chamber: a falling rush of gas, a drop in pitch, crackling ice. */
export function playFreeze() {
    if (!audio()) return;
    const now = context.currentTime;

    hiss(now, 2.3, filter => {
        filter.type = "bandpass";
        filter.Q.value = 1.1;
        filter.frequency.setValueAtTime(5200, now);
        filter.frequency.exponentialRampToValueAtTime(650, now + 1.8);
    }, gain => {
        gain.exponentialRampToValueAtTime(0.3, now + 0.18);
        gain.exponentialRampToValueAtTime(0.0001, now + 2.2);
    });
    hiss(now, 2.6, filter => {
        filter.type = "highpass";
        filter.frequency.value = 7500;
    }, gain => {
        gain.exponentialRampToValueAtTime(0.05, now + 0.3);
        gain.exponentialRampToValueAtTime(0.0001, now + 2.5);
    });

    const drop = context.createOscillator();
    const dropGain = context.createGain();
    drop.type = "sine";
    drop.frequency.setValueAtTime(190, now);
    drop.frequency.exponentialRampToValueAtTime(52, now + 1.3);
    dropGain.gain.setValueAtTime(0.0001, now);
    dropGain.gain.exponentialRampToValueAtTime(0.22, now + 0.08);
    dropGain.gain.exponentialRampToValueAtTime(0.0001, now + 1.5);
    drop.connect(dropGain).connect(output);
    drop.start(now);
    drop.stop(now + 1.6);

    // The ice cracks more often as it sets.
    for (let i = 0; i < 18; i++) {
        const at = now + 0.15 + Math.pow(Math.random(), 0.6) * 1.7;
        ping(at, 2400 + Math.random() * 5200, 0.02 + Math.random() * 0.05, 0.03 + Math.random() * 0.07);
    }

    for (const [delay, frequency] of [[1.75, 1568], [1.83, 2349], [1.91, 3136]]) {
        ping(now + delay, frequency, 0.07, 0.7);
    }
}

/** Plays the ice click on every button, toggle and select of the launcher. */
export function installClickSound() {
    const onClick = event => {
        const target = event.target instanceof Element ? event.target.closest(CLICKABLE) : null;
        if (!target || target.disabled || event.timeStamp - lastClick < CLICK_GAP) return;

        lastClick = event.timeStamp;
        playClick();
    };

    document.addEventListener("click", onClick, true);
    return () => document.removeEventListener("click", onClick, true);
}
