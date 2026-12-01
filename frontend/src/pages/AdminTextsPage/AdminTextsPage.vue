<template>
  <div class="narrow-container">
    <div class="flex justify-between items-end mb-8 mt-4 gap-4">
      <div>
        <h1 class="header-md-text">Text pages</h1>
        <div class="text-sm text-gray-500 mt-1">Total texts: {{ filteredTexts.length }}</div>
      </div>
    </div>

    <div v-if="loading" class="text-center py-12">Loading...</div>

    <div v-else-if="filteredTexts.length > 0" class="grid grid-cols-1 gap-6">
      <div v-for="text in filteredTexts" :key="text.id" class="card-container relative">

        <div class="flex items-start justify-between gap-4 mb-4">
          <div>
            <h1 class="font-bold">{{ text.title }}</h1>
            <div class="mt-1">Pages: {{ groupedPages[text.id]?.length || 0 }}</div>
            <div class="mt-2 break-all">Text ID: {{ text.id }}</div>
          </div>
          <BaseButton @click="openParentText(text.id)">Open Text</BaseButton>
        </div>

        <div v-if="groupedPages[text.id]?.length" class="space-y-2">
          <div
              v-for="page in groupedPages[text.id]"
              :key="page.id"
              class="flex items-center justify-between p-3 border-b border-gray-100 last:border-0 hover:bg-gray-50"
          >
            <div class="font-medium ">
              #{{ page.pageNumber }}
            </div>

            <RouterLink :to="`/page/${page.id}`" class="text-xm text-gray-400 font-mono hidden sm:block">
              {{ page.id }}
            </RouterLink>
            <BaseButton
                @click="removePage(page.id)"
                class="!bg-red-600 hover:!bg-red-700 text-white"
            >
              Delete
            </BaseButton>
          </div>
        </div>

        <div v-else class="mt-6 text-sm text-gray-500 italic">No pages</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import BaseButton from '@/components/BaseButtonComponent.vue'

import type { Text, TextPage } from '@/helpers/http/interfaces'

import {
  deleteTextPage,
  getAllTextPages,
  getAllTexts,
} from '@/helpers/http/sessions'

const router = useRouter()

const texts = ref<Text[]>([])
const pages = ref<TextPage[]>([])

const loading = ref(true)
const query = ref('')

const loadData = async () => {
  loading.value = true

  try {
    const [textsData, pagesData] = await Promise.all([
      getAllTexts(),
      getAllTextPages(),
    ])

    texts.value = textsData || []
    pages.value = pagesData || []
  } finally {
    loading.value = false
  }
}

const groupedPages = computed<Record<string, TextPage[]>>(() => {
  const result: Record<string, TextPage[]> = {}

  for (const page of pages.value) {
    if (!result[page.textId]) {
      result[page.textId] = []
    }

    result[page.textId].push(page)
  }

  Object.values(result).forEach(group => {
    group.sort((a, b) => a.pageNumber - b.pageNumber)
  })

  return result
})

const filteredTexts = computed(() => {
  const q = query.value.trim().toLowerCase()

  if (!q) {
    return texts.value
  }

  return texts.value.filter(text => {
    const titleMatch = text.title
        .toLowerCase()
        .includes(q)

    const pageMatch = (groupedPages.value[text.id] || []).some(page =>
        String(page.pageNumber).includes(q) ||
        page.id.toLowerCase().includes(q)
    )

    return titleMatch || pageMatch
  })
})

const openParentText = (textId: string) => {
  router.push(`/texts/${textId}`)
}

const removePage = async (id: string) => {
  if (!window.confirm('Delete this page?')) {
    return
  }

  await deleteTextPage(id)
  await loadData()
}

onMounted(loadData)
</script>