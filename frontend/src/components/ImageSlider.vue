<template>
  <div
      v-if="isSliderOpen"
      class="fixed inset-0 bg-black bg-opacity-80 flex items-center justify-center z-50"
      tabindex="0"
      @keydown.esc="$emit('close-slider')"
      @keydown.left="prevImage"
      @keydown.right="nextImage"
  >
    <div class="relative dialog-card max-w-[95vw] max-h-[95vh]">
      <button class="absolute top-4 right-4 button-light p-2" @click="$emit('close-slider')">✖</button>
      <button class="absolute top-4 right-16 button-light p-2" @click="openOriginalImage">🔗</button>

      <button class="absolute left-4 top-1/2 -translate-y-1/2 button-light p-2" @click="prevImage">◀</button>

      <img
          v-if="currentSrc"
          :src="currentSrc"
          class="max-w-full max-h-[85vh] object-contain rounded-lg"
          @dblclick="toggleZoom"
      >

      <button class="absolute right-4 top-1/2 -translate-y-1/2 button-light p-2" @click="nextImage">▶</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'

type GalleryImage = { url: string; comment?: string }

const props = defineProps<{
  images: GalleryImage[]
  isSliderOpen: boolean
  startIndex?: number
}>()

const emit = defineEmits<{ (e: 'close-slider'): void }>()

const currentImage = ref(props.startIndex ?? 0)
const zoomed = ref(false)

watch(() => props.startIndex, v => {
  currentImage.value = v ?? 0
})

watch(
    () => props.isSliderOpen,
    open => {
      if (open) currentImage.value = props.startIndex ?? 0
    }
)

const currentSrc = computed(() => props.images[currentImage.value]?.url || '')

const prevImage = () => {
  if (!props.images.length) return
  currentImage.value = (currentImage.value - 1 + props.images.length) % props.images.length
}

const nextImage = () => {
  if (!props.images.length) return
  currentImage.value = (currentImage.value + 1) % props.images.length
}

const openOriginalImage = () => {
  const url = props.images[currentImage.value]?.url
  if (url) window.open(url, '_blank', 'noopener,noreferrer')
}

const toggleZoom = () => {
  zoomed.value = !zoomed.value
}

const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'ArrowLeft') prevImage()
  if (event.key === 'ArrowRight') nextImage()
  if (event.key === 'Escape') emit('close-slider')
}

onMounted(() => window.addEventListener('keydown', handleKeydown))
onUnmounted(() => window.removeEventListener('keydown', handleKeydown))
</script>