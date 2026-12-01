<template>
  <div class="narrow-container">
    <div class="flex justify-between items-end mb-8 mt-4 gap-4">
      <div>
        <h1 class="header-md-text">Text pages</h1>
        <div class="text-sm text-gray-500 mt-1">
          Total: {{ filteredPages.length }}
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-center py-12">
      <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-700"></div>
      <p class="mt-2 text-gray-500">Loading...</p>
    </div>

    <div v-else-if="filteredPages.length > 0" class="grid grid-cols-1 gap-6">
      <div
          v-for="page in filteredPages"
          :key="page.id"
          class="card-container standard-flex-container relative"
      >
        <div class="flex-1 min-w-0">
          <div class="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 class="header-sm-text">
                {{ resolveTextTitle(page.textId) }} · Page {{ page.pageNumber }}
              </h2>

              <RouterLink :to="`/text/${page.textId}`" class="text-sm text-gray-500 mt-1 break-all">
                Text ID: {{ page.textId }}
              </RouterLink>
            </div>

            <div class="flex flex-wrap gap-2">
              <BaseButton @click="openParentText(page.textId)">
                Open text
              </BaseButton>

              <BaseButton @click="removePage(page.id)" class="!bg-gray-700 hover:!bg-gray-800">
                Delete
              </BaseButton>
            </div>
          </div>

          <div class="mt-4 text-sm text-gray-700 whitespace-pre-wrap line-clamp-4">
            {{ page.pureText || 'No text content' }}
          </div>

          <div class="mt-4 grid grid-cols-1 md:grid-cols-3 gap-3 text-sm">
            <div class="bg-gray-50 rounded-lg px-3 py-2">
              Images: {{ page.imagesIDs?.length || 0 }}
            </div>
            <div class="bg-gray-50 rounded-lg px-3 py-2">
              XML gloss: {{ page.glossedTextXML ? 'Yes' : 'No' }}
            </div>
            <div class="bg-gray-50 rounded-lg px-3 py-2">
              Translations XML: {{ page.translationsXML ? 'Yes' : 'No' }}
            </div>
          </div>

          <div class="mt-4 text-xs text-gray-400 break-all">
            Page ID: {{ page.id }}
          </div>
        </div>
      </div>
    </div>

    <div v-else class="text-center py-12 bg-gray-50 rounded-lg border-2 border-dashed">
      <p class="text-gray-500">No pages found</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {RouterLink, useRouter} from 'vue-router'

import BaseButton from '@/components/BaseButtonComponent.vue'
import type { Text, TextPage } from '@/helpers/http/interfaces'
import { deleteTextPage, getAllTextPages, getAllTexts } from '@/helpers/http/sessions'

const router = useRouter()

const pages = ref<TextPage[]>([])
const texts = ref<Text[]>([])
const loading = ref(true)
const query = ref('')

const loadPages = async () => {
  loading.value = true
  try {
    const [pagesData, textsData] = await Promise.all([
      getAllTextPages(),
      getAllTexts(),
    ])
    pages.value = pagesData || []
    texts.value = textsData || []
  } finally {
    loading.value = false
  }
}

const textTitleMap = computed(() => {
  const map = new Map<string, string>()
  for (const text of texts.value) map.set(text.id, text.title)
  return map
})

const resolveTextTitle = (textId: string) => {
  return textTitleMap.value.get(textId) || textId
}

const filteredPages = computed(() => {
  const q = query.value.trim().toLowerCase()
  if (!q) return pages.value

  return pages.value.filter((page) => {
    const title = resolveTextTitle(page.textId).toLowerCase()
    return title.includes(q) || String(page.pageNumber).includes(q) || page.id.toLowerCase().includes(q)
  })
})

const openParentText = (textId: string) => {
  router.push(`/texts/${textId}`)
}

const removePage = async (id: string) => {
  if (!window.confirm('Delete this page?')) return
  await deleteTextPage(id)
  await loadPages()
}

onMounted(loadPages)
</script>