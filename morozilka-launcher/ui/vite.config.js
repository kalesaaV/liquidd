import { defineConfig } from 'vite'
import { svelte } from '@sveltejs/vite-plugin-svelte'

// https://vitejs.dev/config/
export default defineConfig({
    plugins: [
        svelte()
    ],
    server: {
        // Node resolves "localhost" to ::1 on some Linux systems, which leaves the server on IPv6 only while
        // the webview reaches for 127.0.0.1 and hangs. Both ends name the same literal address instead.
        host: "127.0.0.1",
        port: 5173,
        strictPort: true
    }
})
