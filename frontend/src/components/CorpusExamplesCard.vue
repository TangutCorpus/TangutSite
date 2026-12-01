<template>
  <div class="card-container">
    <h2 class="section-label">{{ $t('CorpusExamplesCard.title') }}</h2>

    <div v-if="examples.length" class="flex flex-col gap-6 mt-4">
      <div v-for="(ex, idx) in examples" :key="idx" class="example-item">
        <div class="text-2xl mb-2 flex flex-wrap gap-1">
          <span
              v-for="(seg, sIdx) in ex.segments"
              :key="sIdx"
              :class="seg.highlighted ? 'text-blue-600 font-bold' : ''"
          >{{ seg.text }}</span>
        </div>

        <div class="mt-2 flex items-center justify-between text-[11px]">
          <button
              class="text-blue-700 hover:underline"
              @click="$emit('textClick', ex.textId)"
          >
            {{ ex.textTitle }}
          </button>
          <span v-if="ex.pageNumber != null" class="text-gray-400">
            {{ $t('CorpusExamplesCard.page') }} {{ ex.pageNumber }}
          </span>
        </div>
      </div>
    </div>

    <p v-else class="text-gray-400 text-sm mt-4">{{ $t('CorpusExamplesCard.empty') }}</p>
  </div>
</template>

<script setup lang="ts">
import type { CorpusExample } from '@/helpers/http/interfaces'

defineProps<{
  character: string
  examples: CorpusExample[]
}>()

defineEmits<{ (e: 'textClick', textId: string): void }>()
</script>