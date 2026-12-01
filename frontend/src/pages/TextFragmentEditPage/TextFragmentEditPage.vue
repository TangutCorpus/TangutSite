<template>
  <div class="narrow-container">
    <div class="card-container">
      <TextFragmentEdit v-if="fragment" v-model:fragment="fragment"/>

      <div v-else class="text-center py-10">
        {{ $t('common.loading') }}
      </div>

      <BaseButton
          v-if="fragment"
          class="mt-6 w-full"
          primary
          @click="saveFragment"
      >
        {{ $t('TextFragmentEditPage.save') }}
      </BaseButton>
    </div>
  </div>
</template>

<script setup lang="ts">
import {onMounted, Ref, ref} from 'vue';
import {useRoute, useRouter} from 'vue-router'
import TextFragmentEdit from '@/components/TextFragmentEdit.vue';
import BaseButton from '@/components/BaseButtonComponent.vue';
import TextPage from "@/pages/TextPage/TextPage.vue";
import {getTextPageById, updateTextPage} from "@/helpers/http/sessions";

const route = useRoute();
const router = useRouter()
const fragment: Ref<TextPage> = ref(null);

onMounted(async () => {
  const fragmentId = route.params.id;
  const id = Array.isArray(fragmentId) ? fragmentId[0] : fragmentId
  fragment.value = await getTextPageById(id);
});

const saveFragment = async () => {
  try {
    await updateTextPage(fragment.value.id, fragment.value);
    await router.push(`/page/${route.params.id}`);
  } catch (e) {
    console.error("Save error:", e);
  }
};
</script>