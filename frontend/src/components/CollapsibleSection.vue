<template>
  <div>
    <component :is="tag" class="font-semibold flexbox-center">
      <span>{{ title }}</span>
      <button class="ml-2 text-gray-700" @click="isOpen = !isOpen">▿</button>
    </component>
    <div v-if="isOpen" class="mt-2">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref} from 'vue'
const isOpen = ref(true)
</script>