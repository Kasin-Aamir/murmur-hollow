import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  const isDark = ref(localStorage.getItem('echo_theme') === 'dark')

  watch(isDark, (val) => {
    localStorage.setItem('echo_theme', val ? 'dark' : 'light')
  })

  const toggle = () => {
    isDark.value = !isDark.value
  }

  return { isDark, toggle }
})