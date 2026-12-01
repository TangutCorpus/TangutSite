<template>
  <div class="narrow-container">
    <div class="card-container" v-if="detailsState && galleryState && examplesState">
      <h1 class="header-md-text mb-6 border-b pb-2">Редактирование словарной статьи</h1>

      <div class="grid grid-cols-4 gap-4 mb-6 bg-gray-50 p-4 rounded border">
        <div>
          <label class="block text-xs font-bold text-gray-700">Иероглиф</label>
          <input v-model="form.character" type="text" class="mt-1 w-full border rounded p-2 text-2xl font-serif"/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">Код в юникоде</label>
          <input v-model="form.unicodeCode" type="text" class="mt-1 w-full border rounded p-2 font-mono"
                 placeholder="U+..."/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">«Ключ» в юникоде</label>
          <input v-model="detailsState.raw.unicodeRadical" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">Кол-во черт в юникоде</label>
          <input v-model="detailsState.raw.unicodeStrokes" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
      </div>

      <div class="mb-6 border-b pb-4">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-lg font-bold">Элементы иероглифа</h2>
          <BaseButton @click="addElement" class="text-xs">+ Добавить элемент</BaseButton>
        </div>
        <div v-for="(el, idx) in detailsState.elements" :key="idx"
             class="flex gap-2 mb-2 items-center bg-blue-50 p-2 rounded">
          <input v-model="el.char" placeholder="Сам элемент" class="border rounded p-2 w-1/4 font-serif text-lg"/>
          <input v-model="el.ref" placeholder="Отсылает к (иероглиф)" class="border rounded p-2 w-1/4"/>
          <select v-model="el.usage" class="border rounded p-2 w-1/4 bg-white">
            <option value="semantic">Семантик</option>
            <option value="phonetic">Фонетик</option>
            <option value="chinese_phonetic">Китайский фонетик</option>
            <option value="other">Иное</option>
          </select>
          <button @click="detailsState.elements.splice(idx, 1)" class="text-red-500 font-bold ml-2">✕</button>
        </div>
      </div>

      <div class="mb-6 border-b pb-4">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-lg font-bold">Реконструкции</h2>
          <BaseButton @click="detailsState.reconstructions.push({value: '', type: 'main'})" class="text-xs">+ Добавить
            реконструкцию
          </BaseButton>
        </div>
        <div v-for="(recon, idx) in detailsState.reconstructions" :key="idx" class="flex gap-2 mb-2">
          <input v-model="recon.value" placeholder="Текст реконструкции" class="border rounded p-2 flex-1"/>
          <select v-model="recon.type" class="border rounded p-2 bg-white">
            <option value="main">Основная</option>
            <option value="obsolete">Устаревшая</option>
          </select>
          <button @click="detailsState.reconstructions.splice(idx, 1)" class="text-red-500 font-bold ml-2">✕</button>
        </div>
      </div>

      <div class="mb-6 border-b pb-4">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-lg font-bold">Страницы в словарях</h2>
          <BaseButton @click="detailsState.dictPages.push({dictId: '', page: ''})" class="text-xs">+ Добавить словарь
          </BaseButton>
        </div>
        <div v-for="(dict, idx) in detailsState.dictPages" :key="idx" class="flex gap-2 mb-2">
          <select v-model="dict.dictId" class="border rounded p-2 w-1/2 bg-white">
            <option disabled value="">Выберите словарь из БД...</option>
            <option v-for="d in availableDictionaries" :key="d.id" :value="d.id">{{ d.name }}</option>
          </select>
          <input v-model="dict.page" placeholder="Номер страницы" class="border rounded p-2 flex-1"/>
          <button @click="detailsState.dictPages.splice(idx, 1)" class="text-red-500 font-bold ml-2">✕</button>
        </div>
      </div>

      <div class="mb-6 border-b pb-4">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-lg font-bold">Инициаль, тон и рифма (исконные словари)</h2>
          <BaseButton @click="detailsState.raw.initialsTonesRhymes.push({dictId: '', value: ''})" class="text-xs">+
            Добавить словарь
          </BaseButton>
        </div>
        <div v-for="(itr, idx) in detailsState.raw.initialsTonesRhymes" :key="idx" class="flex gap-2 mb-2">
          <select v-model="itr.dictId" class="border rounded p-2 w-1/2 bg-white">
            <option disabled value="">Выберите словарь из БД...</option>
            <option v-for="d in availableDictionaries" :key="d.id" :value="d.id">{{ d.name }}</option>
          </select>
          <input v-model="itr.value" placeholder="Значение (Инициаль, тон, рифма)" class="border rounded p-2 flex-1"/>
          <button @click="detailsState.raw.initialsTonesRhymes.splice(idx, 1)" class="text-red-500 font-bold ml-2">✕
          </button>
        </div>
      </div>

      <h2 class="text-lg font-bold mb-4">Остальная сырая информация</h2>
      <div class="grid grid-cols-2 gap-x-6 gap-y-4 mb-6 border-b pb-4">
        <div>
          <label class="block text-xs font-bold text-gray-700">Общее количество черт</label>
          <input v-model="detailsState.raw.totalStrokes" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">Фаньце (тангутские словари)</label>
          <input v-model="detailsState.raw.fanqie" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
        <div class="col-span-2">
          <label class="block text-xs font-bold text-gray-700">Анализ структуры из «Моря письмен» (макс. 4
            символа)</label>
          <input v-model="detailsState.raw.structureAnalysis" type="text" maxlength="4"
                 class="mt-1 w-1/2 border rounded p-2 font-serif"/>
        </div>
        <div class="col-span-2">
          <label class="block text-xs font-bold text-gray-700">Китайские иероглифы (записываемые этим
            иероглифом)</label>
          <input v-model="detailsState.raw.chineseChars" type="text" class="mt-1 w-full border rounded p-2"
                 placeholder="В дальнейшем ведет на поиск по текстам"/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">Тибетские слоги</label>
          <input v-model="detailsState.raw.tibetanSyllables" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
        <div>
          <label class="block text-xs font-bold text-gray-700">Санскритские слоги (в т.ч. пали)</label>
          <input v-model="detailsState.raw.sanskritSyllables" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
        <div class="col-span-2">
          <label class="block text-xs font-bold text-gray-700">Родственные слова в остальных гьялронгских языках</label>
          <input v-model="detailsState.raw.cognates" type="text" class="mt-1 w-full border rounded p-2"/>
        </div>
      </div>

      <div class="mb-6 border-b pb-4">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-lg font-bold">Галерея (Формы по текстам)</h2>
          <BaseButton @click="addTextGroup" class="text-xs">+ Добавить памятник</BaseButton>
        </div>

        <div v-for="(group, gIdx) in galleryState.textGroups" :key="gIdx" class="mb-4 bg-gray-50 border p-3 rounded">
          <div class="flex gap-2 mb-3">
            <input v-model="group.textName" placeholder="Название текста/памятника"
                   class="border rounded p-2 flex-1 font-bold"/>
            <button @click="galleryState.textGroups.splice(gIdx, 1)" class="text-red-500 text-sm font-bold ml-2">✕
              Удалить
            </button>
          </div>
          <div class="flex flex-wrap gap-4 mb-3">
            <div
                v-for="(img, iIdx) in group.images"
                :key="img.imageId"
                class="border p-2 rounded bg-white shadow-sm flex flex-col items-center"
            >
              <img
                  :src="`${baseAddress}/images/${img.imageId}`"
                  class="w-32 h-32 object-contain rounded border mb-2"
              />
            <span class="text-xs text-gray-400 mb-1" :title="img.imageId">
              ID: {{ img.imageId.substring(0, 6) }}...
            </span>

              <label class="text-xs flex items-center gap-1 cursor-pointer">
                <input type="checkbox" v-model="img.isPrimary"> Показывать сразу
              </label>

              <input
                  v-model="img.comment"
                  class="mt-2 w-full border rounded p-1 text-xs"
                  placeholder="Комментарий к форме"
              >

              <button @click="group.images.splice(iIdx, 1)" class="text-red-500 text-xs mt-2 font-bold">
                Удалить
              </button>
            </div>

            <div
                v-for="pending in pendingUploads[gIdx] || []"
                :key="pending.uid"
                class="border p-2 rounded bg-yellow-50 shadow-sm flex flex-col items-center w-40"
            >
              <img :src="pending.previewUrl" class="w-32 h-32 object-contain rounded"/>
              <label class="text-xs flex items-center gap-1 cursor-pointer mt-2">
                <input type="checkbox" v-model="pending.isPrimary"> Показывать сразу
              </label>
              <input
                  v-model="pending.comment"
                  class="mt-2 w-full border rounded p-1 text-xs"
                  placeholder="Комментарий"
              >
              <button @click="removePendingImage(gIdx, pending.uid)" class="text-red-500 text-xs mt-2 font-bold">
                Удалить
              </button>
            </div>
          </div>

          <input
              type="file"
              multiple
              @change="e => addPendingImages(e, gIdx)"
              class="text-sm border p-1 rounded bg-white"
              accept="image/*"
          />
        </div>
      </div>

        <div class="mb-6 border-b pb-4">
          <div class="flex justify-between items-center mb-2">
            <h2 class="text-lg font-bold">Составные слова</h2>
            <BaseButton @click="galleryState.compoundWords.push({word: '', translation: ''})" class="text-xs">+ Добавить
              слово
            </BaseButton>
          </div>
          <div v-for="(cw, idx) in galleryState.compoundWords" :key="idx" class="flex gap-2 mb-2">
            <input v-model="cw.word" placeholder="Слово (тангутский)"
                   class="border rounded p-2 flex-1 font-serif text-lg"/>
            <input v-model="cw.translation" placeholder="Перевод" class="border rounded p-2 flex-1"/>
            <button @click="galleryState.compoundWords.splice(idx, 1)" class="text-red-500 font-bold ml-2">✕</button>
          </div>
        </div>

        <div class="mb-6">
          <div class="flex justify-between items-center mb-2">
            <h2 class="text-lg font-bold">Примеры из корпуса текстов</h2>
            <BaseButton @click="examplesState.items.push({textId: '', tangutText: '', translation: ''})"
                        class="text-xs">+ Добавить пример
            </BaseButton>
          </div>
          <div v-for="(ex, idx) in examplesState.items" :key="idx"
               class="flex flex-col gap-2 mb-4 bg-gray-50 border p-3 rounded relative">
            <button @click="examplesState.items.splice(idx, 1)" class="absolute top-2 right-2 text-red-500 font-bold">
              ✕
            </button>
            <div>
              <label class="text-xs text-gray-500 font-bold">ID страницы текста (для перехода):</label>
              <input v-model="ex.textId" placeholder="Например: 123e4567-e89b-..."
                     class="w-full border rounded p-2 mt-1"/>
            </div>
            <div>
              <label class="text-xs text-gray-500 font-bold">Тангутский текст:</label>
              <input v-model="ex.tangutText" class="w-full border rounded p-2 font-serif text-lg mt-1"/>
            </div>
            <div>
              <label class="text-xs text-gray-500 font-bold">Перевод:</label>
              <input v-model="ex.translation" class="w-full border rounded p-2 mt-1"/>
            </div>
          </div>
        </div>

        <BaseButton class="mt-6 w-full text-lg py-3" primary @click="saveArticle">
          Сохранить статью
        </BaseButton>
      </div>

      <div v-else class="text-center py-10">Загрузка...</div>
    </div>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import BaseButton from '@/components/BaseButtonComponent.vue'
import {
  createDictionaryArticle,
  getAllReferences,
  getDictionaryArticle,
  updateDictionaryArticle,
  uploadImages
} from "@/helpers/http/sessions"
import {
  buildArticleDetailsXml,
  buildCorpusExamplesXml,
  buildGalleryXml,
  parseArticleDetailsXml,
  parseCorpusExamplesXml,
  parseGalleryXml,
} from '@/helpers/xml/xmlParser'
import {
  ArticleParsedDetails,
  DictionaryArticleRequest,
  DictionaryItem,
  ParsedExamples,
  ParsedGallery
} from "@/helpers/http/interfaces"

type PendingUpload = {
  uid: string
  file: File
  previewUrl: string
  comment: string
  isPrimary: boolean
}

const baseAddress = import.meta.env.VITE_API_BASE_URL
const pendingUploads = ref<Record<number, PendingUpload[]>>({})
const isSaving = ref(false)
const saveError = ref('')

const route = useRoute()
const router = useRouter()
const currentId = route.params.id || '[[editing]]'
const availableDictionaries = ref<DictionaryItem[]>([])

const form = reactive<DictionaryArticleRequest>({
  character: '',
  unicodeCode: '',
  corpusExamples: '',
  gallery: '',
  details: ''
})

const detailsState = ref<ArticleParsedDetails | null>(null)
const galleryState = ref<ParsedGallery | null>(null)
const examplesState = ref<ParsedExamples | null>(null)

onMounted(async () => {
  availableDictionaries.value = await getAllReferences()

  if (!currentId.startsWith('[[editing]')) {
    const article = await getDictionaryArticle(currentId)
    if (article) {
      form.character = article.character
      form.unicodeCode = article.unicodeCode

      detailsState.value = parseArticleDetailsXml(article.details)
      galleryState.value = parseGalleryXml(article.gallery)
      examplesState.value = parseCorpusExamplesXml(article.corpusExamples)
    }
  } else {
    detailsState.value = parseArticleDetailsXml(null)
    galleryState.value = parseGalleryXml(null)
    examplesState.value = parseCorpusExamplesXml(null)
  }
})

const addElement = () => detailsState.value?.elements.push({char: '', ref: '', usage: 'semantic'})
const addTextGroup = () => galleryState.value?.textGroups.push({textName: '', images: []})

const addPendingImages = (event: Event, groupIndex: number) => {
  const target = event.target as HTMLInputElement
  const files = Array.from(target.files || [])
  if (!files.length) return

  if (!pendingUploads.value[groupIndex]) pendingUploads.value[groupIndex] = []

  for (const file of files) {
    const uid = crypto.randomUUID()
    pendingUploads.value[groupIndex].push({
      uid,
      file,
      previewUrl: URL.createObjectURL(file),
      comment: '',
      isPrimary: pendingUploads.value[groupIndex].length === 0
    })
  }

  target.value = ''
}
const removePendingImage = (groupIndex: number, uid: string) => {
  const list = pendingUploads.value[groupIndex]
  if (!list) return

  const idx = list.findIndex(x => x.uid === uid)
  if (idx === -1) return

  URL.revokeObjectURL(list[idx].previewUrl)
  list.splice(idx, 1)
}

const uploadPendingImages = async () => {
  if (!galleryState.value) return

  for (const [groupKey, list] of Object.entries(pendingUploads.value)) {
    const groupIndex = Number(groupKey)
    const group = galleryState.value.textGroups[groupIndex]
    if (!group) continue

    const files = Array.isArray(list) ? list : []
    if (files.length === 0) continue

    const uploadedIds = await uploadImages(files.map(f => f.file))

    uploadedIds.forEach((id, idx) => {
      const item = files[idx]

      group.images.push({
        imageId: id,
        isPrimary: item.isPrimary,
        comment: item.comment.trim()
      })
    })
  }

  for (const list of Object.values(pendingUploads.value)) {
    list.forEach(item => URL.revokeObjectURL(item.previewUrl))
  }

  pendingUploads.value = {}
}

const saveArticle = async () => {
  if (!detailsState.value || !galleryState.value || !examplesState.value) {
    console.log("HERE")
    return
  }

  isSaving.value = true
  saveError.value = ''

  try {
    await uploadPendingImages()

    const payload = {
      ...form,
      details: buildArticleDetailsXml(detailsState.value),
      gallery: buildGalleryXml(galleryState.value),
      corpusExamples: buildCorpusExamplesXml(examplesState.value)
    }

    if (currentId.startsWith('[[editing]')) {
      const newId = await createDictionaryArticle(payload)
      if (newId) {
        await router.push(`/dict/${newId}`)
      } else {
        throw new Error('Не удалось создать статью')
      }
    } else {
      const id = Array.isArray(route.params.id) ? route.params.id[0] : route.params.id
      const success = await updateDictionaryArticle(id, payload)
      if (success) {
        await router.push(`/dict/${id}`)
      } else {
        throw new Error('Не удалось сохранить изменения')
      }
    }
  } catch (e) {
    console.error(e)
    saveError.value = e instanceof Error ? e.message : 'Произошла ошибка при сохранении'
  } finally {
    isSaving.value = false
  }
}
</script>