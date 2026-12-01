<template>
  <div v-if="text" class="narrow-container grid grid-cols-6 gap-6">
    <div class="col-span-6 text-center mb-4 relative">
      <div class="flexbox-center gap-2 mt-4">
        <h1 class="header-md-text">{{ text.title }}</h1>
        <BaseButton  @click="editTextPage">
          {{ $t('TextPage.edit') }}
        </BaseButton>
      </div>
    </div>

    <div class="col-span-2 card-container self-start">
      <h1 class="text-center text-bold">{{ $t('TextPage.information') }}</h1>
      <div v-for="(fields, section) in JSON.parse(text.metadata)" :key="section" class="text-gray-700">
        {{ availableProperties[section] }}: {{ fields }}
      </div>
    </div>
    <div class="col-span-4">
      <GlossedText :textPages="textPages"/>
    </div>
  </div>
  <div v-else>
    <NotFoundPage />
  </div>
</template>

<script setup lang="ts">
import {onMounted, computed, Ref, ref} from 'vue'
import GlossedText from '@/components/GlossedText.vue'
import {parseXmlComment} from '@/helpers/xml/xmlParser'
import {useRoute, useRouter} from 'vue-router'
import {TextPage} from "@/helpers/http/interfaces";
import {getTextById, getTextPageById} from "@/helpers/http/sessions";
import NotFoundPage from "@/pages/NotFoundPage/NotFoundPage.vue";
import BaseButton from '@/components/BaseButtonComponent.vue'
import {useI18n} from "vue-i18n";

const router = useRouter()
const route = useRoute()
const text: Ref<Text> = ref(null)
const textPages: Ref<TextPage[]> = ref([])
const parsedComment = ref({})
const currentTextId = route.params.id
const {t} = useI18n()

const editTextPage = () => {
  router.push(`/text/${currentTextId}/edit`)
}

onMounted(async () => {
  const textId = Array.isArray(currentTextId) ? currentTextId[0] : currentTextId
  text.value = await getTextById(textId)
  parsedComment.value = parseXmlComment(text.value.comment)

  for (const pageId of text.value.pageIds) {
    const page = await getTextPageById(pageId)
    textPages.value.push(page)
  }
})

const availableProperties = computed(() => ({
  author: t('TextMetadataEdit.author'),
  date: t('TextMetadataEdit.date'),
  description: t('TextMetadataEdit.description'),
  material: t('TextMetadataEdit.material'),
  storage: t('TextMetadataEdit.storage'),
  catalog: t('TextMetadataEdit.catalog'),
  repository: t('TextMetadataEdit.repository'),
  form: t('TextMetadataEdit.form'),
  height: t('TextMetadataEdit.height'),
  width: t('TextMetadataEdit.width'),
  frameType: t('TextMetadataEdit.frameType'),
  frameHeight: t('TextMetadataEdit.frameHeight'),
  pages: t('TextMetadataEdit.pages'),
  linesPerPage: t('TextMetadataEdit.linesPerPage'),
  charactersPerLine: t('TextMetadataEdit.charactersPerLine')
}))
</script>
