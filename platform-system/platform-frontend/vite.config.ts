import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import { visualizer } from 'rollup-plugin-visualizer'
import viteCompression from 'vite-plugin-compression'

export default defineConfig({
  plugins: [
    vue(),
    // Bundle analyzer (only in build mode with ANALYZE=true)
    process.env.ANALYZE === 'true' && visualizer({
      open: true,
      filename: 'dist/stats.html',
      gzipSize: true,
      brotliSize: true
    }),
    // Gzip compression
    viteCompression({
      verbose: true, // Output compression details
      disable: false,
      threshold: 10240, // Only compress files larger than 10kb
      algorithm: 'gzip',
      ext: '.gz'
    }),
    // Brotli compression (better than gzip, but less browser support)
    viteCompression({
      verbose: true,
      disable: false,
      threshold: 10240,
      algorithm: 'brotliCompress',
      ext: '.br'
    })
  ].filter(Boolean),
  
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  
  server: {
    port: 5173,
    host: true,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  
  // Production build optimization
  build: {
    // Output directory
    outDir: 'dist',
    
    // Generate sourcemap for production (optional, disable in production)
    sourcemap: false,
    
    // Rollup options
    rollupOptions: {
      output: {
        // Code splitting strategy
        manualChunks: (id) => {
          // Vendor chunks
          if (id.includes('node_modules')) {
            if (id.includes('@element-plus/icons-vue')) {
              return 'element-plus'
            }
            if (id.includes('element-plus')) {
              return 'element-plus'
            }
            if (id.includes('vue') || id.includes('pinia') || id.includes('vue-router')) {
              return 'vue-vendor'
            }
            if (id.includes('axios')) {
              return 'axios'
            }
            // Other vendor libraries
            return 'vendor'
          }
          
          // Business logic chunks
          if (id.includes('/views/')) {
            const match = id.match(/views\/(\w+)\//)
            if (match) {
              return `page-${match[1]}`
            }
          }
        },
        
        // Chunk file naming
        chunkFileNames: (chunkInfo) => {
          const facadeModuleId = chunkInfo.facadeModuleId ? chunkInfo.facadeModuleId.split('/').pop() : 'chunk'
          return `assets/js/[name].[hash].js`
        },
        entryFileNames: 'assets/js/[name].[hash].js',
        assetFileNames: (assetInfo) => {
          const info = assetInfo.name?.split('.')
          let extType = info?.[info.length - 1]
          
          if (/\.(mp4|webm|ogg|mp3|wav|flac|aac)(\?.*)?$/i.test(assetInfo.name || '')) {
            extType = 'media'
          } else if (/\.(png|jpe?g|gif|svg|ico|webp)(\?.*)?$/i.test(assetInfo.name || '')) {
            extType = 'images'
          } else if (/\.(woff2?|eot|ttf|otf)(\?.*)?$/i.test(assetInfo.name || '')) {
            extType = 'fonts'
          }
          
          return `assets/${extType}/[name].[hash].[ext]`
        }
      }
    },
    
    // Chunk size warning limit (kb)
    chunkSizeWarningLimit: 1000,
    
    // Minify options
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true, // Remove console.log in production
        drop_debugger: true, // Remove debugger in production
        pure_funcs: ['console.log', 'console.info', 'console.debug'], // Remove specific functions
        passes: 2 // Multiple passes for better compression
      },
      mangle: {
        safari10: true // Fix Safari 10+ issues
      },
      format: {
        comments: false // Remove all comments
      }
    },
    
    // CSS code splitting
    cssCodeSplit: true,
    
    // Asset inline limit (kb) - files smaller than this will be inlined as base64
    assetsInlineLimit: 4096,
    
    // Report compressed size (can be slow for large projects)
    reportCompressedSize: true,
    
    // Target browsers
    target: 'es2015'
  },
  
  // Dependency optimization
  optimizeDeps: {
    include: [
      'vue',
      'vue-router',
      'pinia',
      'element-plus',
      '@element-plus/icons-vue',
      'axios',
      'echarts'
    ]
  },
  
  // CSS options
  css: {
    preprocessorOptions: {
      scss: {
        // additionalData: `@use "@/styles/variables.scss" as *;`
      }
    },
    // CSS modules
    modules: {
      localsConvention: 'camelCase'
    }
  },
  
  // Esbuild options (faster than terser for development)
  esbuild: {
    drop: ['console', 'debugger'] // Drop console and debugger in production
  }
})
