<template>
  <div v-if="article && details" class="narrow-container flex flex-col gap-6">

    <div class="card-container text-center relative">
      <div class="flexbox-center gap-4 mt-2">
        <h1 class="text-8xl font-serif">{{ article.character }}</h1>
      </div>
      <BaseButton class="absolute top-4 right-4" @click="editArticle">Редактировать</BaseButton>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">

      <div class="col-span-1 flex flex-col gap-6">
        <div class="card-container bg-blue-50 border border-blue-100">
          <h2 class="font-bold text-center mb-3">Элементы иероглифа</h2>
          <div v-if="details.elements.length === 0" class="text-gray-400 text-sm text-center">Нет данных</div>
          <div v-for="(el, idx) in details.elements" :key="idx" class="border-b border-blue-200 last:border-0 py-2">
            <div class="flex items-center justify-between">
              <span class="text-3xl font-serif">{{ el.char }}</span>
              <div class="text-right text-sm">
                <div class="text-gray-600 italic">{{ getUsageLabel(el.usage) }}</div>
                <div v-if="el.ref">
                  Отсылает к:
                  <router-link :to="{ path: '/search', query: { query: el.ref, mode: 'dict' }}" class="text-blue-600 hover:underline font-bold">
                    {{ el.ref }}
                  </router-link>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card-container">
          <h2 class="font-bold text-center mb-3">Реконструкции</h2>
          <div class="flex flex-col gap-2">
            <div v-for="(recon, idx) in details.reconstructions" :key="idx"
                 class="p-2 rounded-md text-center border"
                 :class="recon.type === 'main' ? 'bg-green-50 border-green-200 font-bold' : 'bg-gray-100 border-gray-300 text-gray-500'">
              {{ recon.value }}
              <span v-if="recon.type === 'obsolete'" class="text-xs text-red-400 ml-2 uppercase">[Устар.]</span>
            </div>
          </div>
        </div>
      </div>

      <div class="col-span-2 card-container self-start">
        <h2 class="font-bold text-center mb-4 text-xl">Сырая информация</h2>
        <div class="grid grid-cols-2 gap-x-6 gap-y-4 text-sm text-gray-800">

          <div class="col-span-2 bg-gray-50 p-3 rounded border" v-if="details.dictPages.length > 0">
            <strong class="block mb-1">Номера страниц в словарях:</strong>
            <ul class="list-disc pl-5">
              <li v-for="d in details.dictPages" :key="d.dictId">{{ getDictName(d.dictId) }} — стр. {{ d.page }}</li>
            </ul>
          </div>

          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Код в юникоде</span><span class="font-mono">{{ article.unicodeCode || '—' }}</span>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Ключ в юникоде</span><span>{{ details.raw.unicodeRadical || '—' }}</span>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Кол-во черт (юникод)</span><span>{{ details.raw.unicodeStrokes || '—' }}</span>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Общее количество черт</span><span>{{ details.raw.totalStrokes || '—' }}</span>
          </div>

          <div class="col-span-2 bg-gray-50 p-3 rounded border" v-if="details.raw.initialsTonesRhymes.length > 0">
            <strong class="block mb-1">Инициаль, тон и рифма (по словарям):</strong>
            <ul class="list-disc pl-5">
              <li v-for="itr in details.raw.initialsTonesRhymes" :key="itr.dictId">{{ getDictName(itr.dictId) }}: <strong>{{ itr.value }}</strong></li>
            </ul>
          </div>

          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Фаньце (тангутские словари)</span><span>{{ details.raw.fanqie || '—' }}</span>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Структура из «Моря письмен»</span><span class="font-serif text-lg tracking-widest">{{ details.raw.structureAnalysis || '—' }}</span>
          </div>
          <div class="col-span-2 flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Китайские иероглифы</span>
            <div>
              <router-link v-if="details.raw.chineseChars" :to="{ path: '/search', query: { query: details.raw.chineseChars, mode: 'texts' }}" class="text-blue-600 hover:underline">{{ details.raw.chineseChars }}</router-link>
              <span v-else>—</span><span class="text-xs text-gray-400 ml-2">(переход к корпусу)</span>
            </div>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Тибетские слоги</span><span>{{ details.raw.tibetanSyllables || '—' }}</span>
          </div>
          <div class="flex flex-col border-b pb-2">
            <span class="text-gray-500 text-xs">Санскритские слоги (вкл. пали)</span><span>{{ details.raw.sanskritSyllables || '—' }}</span>
          </div>
          <div class="col-span-2 flex flex-col pt-2">
            <span class="text-gray-500 text-xs">Родственные слова в гьялронгских языках</span><span>{{ details.raw.cognates || '—' }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="gallery" class="card-container border-t-4 border-blue-500 mt-4">
      <h2 class="font-bold text-2xl mb-6">Галерея (Формы из текстов)</h2>
      <div v-if="gallery.textGroups.length === 0" class="text-gray-400">Галерея пуста</div>

      <div v-for="group in gallery.textGroups" :key="group.textName" class="mb-8 border-b pb-6 last:border-0 last:pb-0">
        <h3 class="font-bold text-lg mb-3 text-gray-700 bg-gray-50 p-2 rounded">Памятник: {{ group.textName }}</h3>

        <div class="flex flex-wrap gap-4 mb-2">
          <div v-for="img in group.images.filter(i => i.isPrimary)" :key="img.imageId" class="border p-2 rounded shadow-sm hover:shadow transition-shadow bg-white">
            <img v-if="imageUrls[img.imageId]" :src="imageUrls[img.imageId]" class="w-32 h-32 object-contain" />
            <div v-else class="w-32 h-32 flexbox-center bg-gray-100 text-xs text-gray-400 animate-pulse">Загрузка...</div>
            <p>{{img.comment}}</p>
          </div>
        </div>

        <div v-if="group.images.filter(i => !i.isPrimary).length > 0" class="mt-4">
          <button @click="expandedGallery[group.textName] = !expandedGallery[group.textName]" class="text-blue-600 hover:underline text-sm font-bold flex items-center gap-1">
            {{ expandedGallery[group.textName] ? '▲ Скрыть остальные формы' : `▼ Показать остальные формы (${group.images.filter(i => !i.isPrimary).length})` }}
          </button>

          <div v-show="expandedGallery[group.textName]" class="flex flex-wrap gap-4 mt-3 bg-gray-50 p-4 rounded border">
            <div v-for="img in group.images.filter(i => !i.isPrimary)" :key="img.imageId" class="border p-2 rounded shadow-sm bg-white">
              <img v-if="imageUrls[img.imageId]" :src="imageUrls[img.imageId]" class="w-24 h-24 object-contain" />
              <div v-else class="w-24 h-24 flexbox-center bg-gray-100 text-xs text-gray-400">Загрузка...</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="gallery && gallery.compoundWords.length > 0" class="card-container border-t-4 border-green-500 mt-4">
      <h2 class="font-bold text-2xl mb-4">Составные слова</h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4">
        <div v-for="(cw, idx) in gallery.compoundWords" :key="idx" class="bg-gray-50 p-4 rounded border hover:bg-green-50 transition-colors">
          <div class="text-3xl font-serif mb-2 text-gray-800">{{ cw.word }}</div>
          <div class="text-gray-600 text-sm">{{ cw.translation }}</div>
        </div>
      </div>
    </div>

    <div v-if="examples && examples.items.length > 0" class="card-container border-t-4 border-purple-500 mt-4 mb-10">
      <h2 class="font-bold text-2xl mb-4">Примеры из корпуса текстов</h2>
      <div class="flex flex-col gap-4">
        <div v-for="(ex, idx) in examples.items" :key="idx" class="border p-5 rounded-lg bg-gray-50 relative hover:shadow-md transition-shadow">
          <router-link
              v-if="ex.textId"
              :to="`/page/${ex.textId}`"
              class="absolute top-4 right-4 bg-purple-100 text-purple-800 px-3 py-1 rounded text-sm font-bold hover:bg-purple-200"
          >
            Перейти к тексту ➔
          </router-link>

          <div class="text-2xl font-serif mb-3 pr-32 text-gray-800">{{ ex.tangutText }}</div>
          <div class="text-gray-700 italic border-l-4 border-purple-300 pl-3">{{ ex.translation }}</div>
        </div>
      </div>
    </div>

  </div>
  <div v-else class="text-center py-10">Загрузка...</div>
</template>

<script setup lang="ts">
import { onMounted, ref, Ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BaseButton from '@/components/BaseButtonComponent.vue'
import {
  DictionaryArticle,
  ParsedGallery,
  ParsedExamples,
  DictionaryItem,
  ArticleParsedDetails
} from "@/helpers/http/interfaces"
import {getAllReferences, getDictionaryArticle, getImage} from "@/helpers/http/sessions"
import { parseArticleDetailsXml, parseGalleryXml, parseCorpusExamplesXml } from '@/helpers/xml/xmlParser'

const route = useRoute()
const router = useRouter()

const article: Ref<DictionaryArticle | null> = ref(null)
const details: Ref<ArticleParsedDetails | null> = ref(null)
const gallery: Ref<ParsedGallery | null> = ref(null)
const examples: Ref<ParsedExamples | null> = ref(null)

const dictionaries: Ref<DictionaryItem[]> = ref([])
const imageUrls = ref<Record<string, string>>({})
const expandedGallery = ref<Record<string, boolean>>({})

onMounted(async () => {
  dictionaries.value = await getAllReferences()

  const id = Array.isArray(route.params.id) ? route.params.id[0] : route.params.id
  article.value = await getDictionaryArticle(id)

  if (article.value) {
    details.value = parseArticleDetailsXml(article.value.details)
    gallery.value = parseGalleryXml(article.value.gallery)
    examples.value = parseCorpusExamplesXml(article.value.corpusExamples)

    await loadImages()
  }
})

const loadImages = async () => {
  if (!gallery.value) return;
  // Итерируемся по всем картинкам галереи и скачиваем их
  for (const group of gallery.value.textGroups) {
    expandedGallery.value[group.textName] = false; // По умолчанию скрываем
    for (const img of group.images) {
      if (!imageUrls.value[img.imageId]) {
        try {
          const blob = await getImage(img.imageId);
          if (blob) {
            imageUrls.value[img.imageId] = URL.createObjectURL(blob);
          }
        } catch (e) {
          console.error("Не удалось загрузить картинку:", img.imageId);
        }
      }
    }
  }
}

const getDictName = (id: string) => dictionaries.value.find(d => d.id === id)?.name || `Словарь ID: ${id}`

const getUsageLabel = (usage: string) => {
  const map: Record<string, string> = { semantic: 'Семантик', phonetic: 'Фонетик', chinese_phonetic: 'Китайский фонетик', other: 'Иное' }
  return map[usage] || 'Иное'
}

const editArticle = () => {
  router.push(`/dict/${article.value?.id}/edit`)
}
</script>