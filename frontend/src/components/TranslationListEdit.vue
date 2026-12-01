<template>
  <div>
    <label class="block header-semibold-text">{{ $t('TranslationListEdit.editTranslations') }}</label>

    <div class="rounded-lg mb-6 left-border-card">
      <GlossedTextXMLEditor v-model="localText" height="220px" />

      <button class="button-primary" @click="addTranslation">{{ $t('TranslationListEdit.addTranslation') }}</button>
      <div v-for="(translation, index) in localTranslations" :key="index" class="mt-2 flexbox-center">
        <select v-model="translation.lang" class="p-2 border rounded mr-2" @change="updateTranslations">
          <option value="ru">{{ $t('languages.ru') }}</option>
          <option value="en">{{ $t('languages.en') }}</option>
          <option value="zh_tw">{{ $t('languages.zh_tw') }}</option>
          <option value="zh_cn">{{ $t('languages.zh_cn') }}</option>
        </select>
        <textarea v-model="translation.text" class="form-textarea" @input="updateTranslations"
                  :placeholder="$t('TranslationListEdit.enterTranslation')"/>
        <button class="ml-2 text-red-500" @click="removeTranslation(index)">✖</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import parseTranslationsXML, { buildTranslationsXML } from "@/helpers/xml/xmlParser";
import GlossedTextXMLEditor from "@/components/GlossedTextXMLEditor.vue";

const props = defineProps({
  pureText: String,
  glossedText: String,
  translations: String,
})
const emit = defineEmits(['update:pureText', 'update:glossedText', 'update:translations'])
const localText = ref(props.glossedText || '')
const localTranslations = ref(parseTranslationsXML(props.translations));

watch(() => props.translations, (newXml) => {
  const parsed = parseTranslationsXML(newXml as string)
  if (JSON.stringify(parsed) !== JSON.stringify(localTranslations.value)) {
    localTranslations.value = parsed
  }
}, { immediate: true })

watch(() => props.glossedText, (newVal) => {
  if (newVal !== undefined && newVal !== localText.value) {
    localText.value = newVal || ''
  }
})

watch(localText, (newValue) => {
  emit('update:glossedText', newValue)
  emit('update:pureText', newValue.replace(/<[^>]*>/g, ''))
})

watch(localTranslations, (newValue) => {
  const xml = buildTranslationsXML(newValue)
  if (xml !== props.translations) {
    emit('update:translations', xml)
  }
}, { deep: true })

const addTranslation = () => {
  localTranslations.value.push({ lang: 'ru', text: '' });
};

const removeTranslation = (index: number) => {
  localTranslations.value.splice(index, 1);
};
</script>