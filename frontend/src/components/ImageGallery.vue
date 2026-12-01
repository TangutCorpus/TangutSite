<template>
  <div class="card-container relative max-h-[50vh] overflow-hidden flex items-center justify-center">
    <button
        class="absolute left-2 top-1/2 -translate-y-1/2 button-helper"
        :disabled="!images.length"
        @click="prevImage"
    >◀</button>

    <img
        v-if="currentSrc"
        :src="currentSrc"
        class="w-auto max-h-full mx-auto cursor-pointer rounded-lg object-contain"
        @click="$emit('open-slider', currentImage)"
    >

    <div v-else class="text-sm text-gray-400 py-10">Нет изображений</div>

    <button
        class="absolute right-2 top-1/2 -translate-y-1/2 button-helper"
        :disabled="!images.length"
        @click="nextImage"
    >▶</button>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

type GalleryImage = { url: string; comment?: string }

const props = defineProps<{ images: GalleryImage[] }>()
defineEmits<{ (e: 'open-slider', index: number): void }>()

const currentImage = ref(0)

watch(
    () => props.images,
    () => { currentImage.value = 0 },
    { deep: true }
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
</script>