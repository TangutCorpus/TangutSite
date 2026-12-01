<template>
  <div class="narrow-container">
    <div class="flex justify-between items-end mb-8 mt-4">
      <div>
        <h1 class="header-md-text">Dictionary articles</h1>
        <div class="text-sm text-gray-500 mt-1">
          Articles: {{ articles.length }} · References: {{ references.length }}
        </div>
      </div>
    </div>

    <div v-if="loading" class="text-center py-12">
      <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-700"></div>
      <p class="mt-2 text-gray-500">Loading...</p>
    </div>

    <div v-else class="grid grid-cols-1 gap-8">
      <section>
        <div class="flex items-center justify-between mb-4">
          <h2 class="header-sm-text">Articles</h2>
        </div>

        <div v-if="articles.length > 0" class="grid grid-cols-1 gap-6">
          <div
              v-for="article in articles"
              :key="article.id"
              class="card-container standard-flex-container relative"
          >
            <div class="flex-1 min-w-0">
              <div class="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <h3 class="header-sm-text">
                    {{ article.character }} <span class="text-gray-400 text-base">{{ article.unicodeCode }}</span>
                  </h3>

                  <div class="text-sm text-gray-600 mt-1 whitespace-pre-wrap line-clamp-3">
                    {{ article.details || 'No details' }}
                  </div>
                </div>

                <div class="flex flex-wrap gap-2">
                  <BaseButton @click="openArticle(article.id)">
                    Open
                  </BaseButton>

                  <BaseButton @click="removeArticle(article.id)" class="!bg-gray-700 hover:!bg-gray-800">
                    Delete
                  </BaseButton>
                </div>
              </div>

              <div class="mt-4 text-sm text-gray-500">
                Corpus examples:
                <span class="text-gray-700">{{ article.corpusExamples || '—' }}</span>
              </div>

              <div class="mt-2 text-xs text-gray-400 break-all">
                ID: {{ article.id }}
              </div>
            </div>
          </div>
        </div>

        <div v-else class="text-center py-12 bg-gray-50 rounded-lg border-2 border-dashed">
          <p class="text-gray-500">No dictionary articles found</p>
        </div>
      </section>

      <section class="card-container standard-flex-container">
        <div class="flex items-center justify-between gap-3 mb-4">
          <h2 class="header-sm-text">Dictionary references</h2>
          <span class="text-sm text-gray-500">
            {{ editingReferenceId ? 'Editing existing reference' : 'Create new reference' }}
          </span>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <label class="block">
            <div class="text-sm text-gray-500 mb-1">Name</div>
            <input v-model="referenceForm.name" class="w-full border rounded-lg px-3 py-2 bg-white" />
          </label>

          <label class="block">
            <div class="text-sm text-gray-500 mb-1">Abbreviation</div>
            <input v-model="referenceForm.abbreviation" class="w-full border rounded-lg px-3 py-2 bg-white" />
          </label>

          <label class="block">
            <div class="text-sm text-gray-500 mb-1">Version</div>
            <input v-model="referenceForm.version" class="w-full border rounded-lg px-3 py-2 bg-white" />
          </label>
        </div>

        <div class="flex flex-wrap gap-2 mt-4">
          <BaseButton @click="saveReference">
            {{ editingReferenceId ? 'Update reference' : 'Add reference' }}
          </BaseButton>

          <BaseButton v-if="editingReferenceId" @click="resetReferenceForm" class="!bg-gray-700 hover:!bg-gray-800">
            Cancel
          </BaseButton>
        </div>

        <div class="mt-6 grid grid-cols-1 md:grid-cols-2 gap-4">
          <div
              v-for="reference in references"
              :key="reference.id"
              class="border rounded-xl p-4 bg-gray-50"
          >
            <div class="flex items-start justify-between gap-3">
              <div>
                <div class="font-semibold">{{ reference.name }}</div>
                <div class="text-sm text-gray-500">
                  {{ reference.abbreviation }} · {{ reference.version }}
                </div>
                <div class="text-xs text-gray-400 mt-2 break-all">
                  ID: {{ reference.id }}
                </div>
              </div>

              <div class="flex flex-col gap-2 shrink-0">
                <button class="button-primary" @click="editReference(reference)">
                  Edit
                </button>
                <button class="button-primary !bg-gray-700 hover:!bg-gray-800" @click="removeReference(reference.id)">
                  Delete
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import BaseButton from '@/components/BaseButtonComponent.vue'
import type { DictionaryArticle, DictionaryReference, DictionaryReferenceRequest } from '@/helpers/http/interfaces'
import {
  createReferences,
  deleteDictionaryArticle,
  deleteReferences,
  getAllDictionaryResults,
  getAllReferences,
  updateReferences,
} from '@/helpers/http/sessions'

const router = useRouter()

const articles = ref<DictionaryArticle[]>([])
const references = ref<DictionaryReference[]>([])
const loading = ref(true)

const editingReferenceId = ref<string | null>(null)
const referenceForm = reactive<DictionaryReferenceRequest>({
  name: '',
  abbreviation: '',
  version: '',
})

const loadData = async () => {
  loading.value = true
  try {
    const [articlesData, referencesData] = await Promise.all([
      getAllDictionaryResults(),
      getAllReferences(),
    ])
    articles.value = articlesData || []
    references.value = referencesData || []
  } finally {
    loading.value = false
  }
}

const openArticle = (id: string) => {
  router.push(`/dict/articles/${id}`)
}

const removeArticle = async (id: string) => {
  if (!window.confirm('Delete this article?')) return
  await deleteDictionaryArticle(id)
  await loadData()
}

const resetReferenceForm = () => {
  editingReferenceId.value = null
  referenceForm.name = ''
  referenceForm.abbreviation = ''
  referenceForm.version = ''
}

const editReference = (reference: DictionaryReference) => {
  editingReferenceId.value = reference.id
  referenceForm.name = reference.name as string
  referenceForm.abbreviation = reference.abbreviation as string
  referenceForm.version = reference.version as string
}

const saveReference = async () => {
  const payload: DictionaryReferenceRequest = {
    name: referenceForm.name.trim(),
    abbreviation: referenceForm.abbreviation.trim(),
    version: referenceForm.version.trim(),
  }

  if (!payload.name || !payload.abbreviation || !payload.version) return

  if (editingReferenceId.value) {
    await updateReferences(editingReferenceId.value, payload)
  } else {
    await createReferences(payload)
  }

  resetReferenceForm()
  await loadData()
}

const removeReference = async (id: string) => {
  if (!window.confirm('Delete this reference?')) return
  await deleteReferences(id)
  await loadData()
}

onMounted(loadData)
</script>