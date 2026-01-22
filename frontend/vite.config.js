import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

// The plugin ships as CJS; default export lives on .default when imported from ESM.
const uniPlugin = typeof uni === 'function' ? uni : uni.default

export default defineConfig({
  plugins: [uniPlugin()]
})
