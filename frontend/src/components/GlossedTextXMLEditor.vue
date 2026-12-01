<template>
  <div class="gxml-root">

    <!-- Toolbar -->
    <div class="gxml-toolbar">
      <span class="gxml-toolbar__title">Glossed Text XML</span>

      <div class="gxml-toolbar__actions">
        <button class="gtbtn" :class="{ 'gtbtn--active': showLinkPanel }" @click="showLinkPanel = !showLinkPanel">
          Link
        </button>

        <div class="gtbtn-sep" aria-hidden="true" />

        <button class="gtbtn" title="Wrap selection in <w>" @click="wrapSelection('w')">
          &lt;w&gt;
        </button>
        <button class="gtbtn" title="Wrap selection in <m>" @click="wrapSelection('m')">
          &lt;m&gt;
        </button>

        <div class="gtbtn-sep" aria-hidden="true" />

        <button class="gtbtn" @click="foldAll" title="Fold all">
          Fold
        </button>
        <button class="gtbtn" @click="unfoldAll" title="Unfold all">
          Unfold
        </button>

        <div class="gtbtn-sep" aria-hidden="true" />

        <span v-if="isValid" class="gxml-badge gxml-badge--ok">
          Valid
        </span>
        <span v-else class="gxml-badge gxml-badge--err">
          Error
        </span>
      </div>
    </div>

    <Transition name="panel-slide">
      <div v-if="showLinkPanel" class="gxml-link-panel">
        <p class="gxml-link-panel__heading">
          Insert dictionary link
        </p>

        <div class="gxml-link-fields">
          <div class="gxml-link-field gxml-link-field--wide">
            <label class="gxml-field-label">Entry ID</label>
            <div class="gxml-field-prefix-input">
              <span class="gxml-field-prefix">/dict/</span>
              <input
                  ref="idInputRef"
                  v-model="linkId"
                  class="gxml-input gxml-input--mono"
                  placeholder="43ec41ee-78b8-41cd-b644-f2f1ff77656a"
                  @paste.prevent="handleIdPaste"
                  @input="onLinkFieldInput"
              />
            </div>
          </div>

          <div class="gxml-link-field">
            <label class="gxml-field-label">Display text</label>
            <input
                v-model="linkDisplay"
                class="gxml-input gxml-input--tangut"
                placeholder="𗔟"
                @input="onLinkFieldInput"
            />
          </div>
        </div>

        <div v-if="linkId" class="gxml-link-preview">
          <span class="gxml-link-preview__label">Preview</span>
          <code class="gxml-link-preview__code">&lt;ref target="/dict/{{ linkId }}"&gt;{{ linkDisplay || '…' }}&lt;/ref&gt;</code>
        </div>

        <div class="gxml-link-panel__footer">
          <p class="gxml-paste-hint">
            Paste a full URL — the UUID is extracted automatically
          </p>
          <div class="gxml-link-panel__btns">
            <button class="gxml-btn gxml-btn--ghost" @click="showLinkPanel = false">Cancel</button>
            <button class="gxml-btn gxml-btn--primary" :disabled="!linkId" @click="insertLink">
              Insert
            </button>
          </div>
        </div>

        <div v-if="recentLinks.length" class="gxml-recents">
          <span class="gxml-recents__label">Recent</span>
          <button
              v-for="r in recentLinks"
              :key="r.id"
              class="gxml-recent-chip"
              :title="r.id"
              @click="fillRecent(r)"
          >{{ r.display }}</button>
        </div>
      </div>
    </Transition>

    <!-- CodeMirror editor -->
    <div class="gxml-editor-wrap">
      <codemirror
          v-model="internalValue"
          :extensions="cmExtensions"
          :style="{ height: height }"
          @ready="onEditorReady"
          @update="onEditorUpdate"
      />
    </div>

    <!-- Error bar -->
    <Transition name="err-slide">
      <div v-if="!isValid && errorMessage" class="gxml-error-bar">
        {{ errorMessage }}
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Codemirror } from 'vue-codemirror'
import { xml } from '@codemirror/lang-xml'
import { EditorView, keymap } from '@codemirror/view'
import { defaultKeymap, indentWithTab } from '@codemirror/commands'
import { foldAll, unfoldAll } from '@codemirror/language'
import { linter, type Diagnostic } from '@codemirror/lint'
import { oneDark } from '@codemirror/theme-one-dark'

const props = withDefaults(defineProps<{
  modelValue: string
  height?: string
  dark?: boolean
}>(), {
  height: '280px',
  dark: false,
})

const emit = defineEmits<{
  (e: 'update:modelValue', v: string): void
}>()

// ── editor state ───────────────────────────────────────────────
const editorViewRef = ref<EditorView | null>(null)
const internalValue = ref(props.modelValue)

watch(() => props.modelValue, (v) => {
  if (v !== internalValue.value) internalValue.value = v
})

watch(internalValue, (v) => emit('update:modelValue', v))

// ── XML validation ─────────────────────────────────────────────
const isValid = ref(true)
const errorMessage = ref('')

const xmlLinter = linter((view) => {
  const text = view.state.doc.toString()
  const diagnostics: Diagnostic[] = []
  if (!text.trim()) { isValid.value = true; errorMessage.value = ''; return diagnostics }
  try {
    const doc = new DOMParser().parseFromString(`<_root_>${text}</_root_>`, 'application/xml')
    const err = doc.querySelector('parsererror')
    if (err) {
      isValid.value = false
      const raw = err.textContent || 'Invalid XML'
      errorMessage.value = raw.split('\n').find(l => l.trim())?.trim().substring(0, 120) ?? raw
      diagnostics.push({ from: 0, to: text.length, severity: 'error', message: errorMessage.value })
    } else {
      isValid.value = true
      errorMessage.value = ''
    }
  } catch { /* noop */ }
  return diagnostics
})

// ── CodeMirror extensions ──────────────────────────────────────
const cmExtensions = computed(() => [
  xml({
    elements: [
      { name: 'line',   children: ['w', 'ref', 'gap'] },
      { name: 'w',      children: ['m', 'ref'] },
      { name: 'm',      children: ['ref'], attributes: ['gloss', 'function'] },
      { name: 'ref',    attributes: ['target'] },
      { name: 'gap',    attributes: ['reason'] },
    ],
    attrs: [
      { name: 'target' },
      { name: 'gloss' },
      { name: 'function' },
      { name: 'n' },
      { name: 'reason' },
    ],
  }),
  xmlLinter,
  keymap.of([indentWithTab, ...defaultKeymap]),
  EditorView.lineWrapping,
  ...(props.dark ? [oneDark] : [lightTheme]),
])

// Light theme that matches the app's neutral palette
const lightTheme = EditorView.theme({
  '&': {
    fontSize: '13.5px',
    fontFamily: "'JetBrains Mono', 'Fira Mono', 'Cascadia Code', monospace",
    backgroundColor: '#fafaf9',
    borderRadius: '0',
  },
  '.cm-content': { padding: '12px 4px', caretColor: '#111' },
  '.cm-line': { paddingLeft: '4px' },
  '.cm-gutters': {
    backgroundColor: '#f3f2ef',
    borderRight: '1px solid #e5e5e2',
    color: '#a8a29e',
    fontFamily: "'JetBrains Mono', monospace",
    fontSize: '12px',
    minWidth: '40px',
  },
  '.cm-activeLineGutter': { backgroundColor: '#ece9e3' },
  '.cm-activeLine': { backgroundColor: '#f0ede5' },
  '.cm-selectionBackground': { backgroundColor: '#c8d4f0 !important' },
  '&.cm-focused .cm-selectionBackground': { backgroundColor: '#b3c4f0 !important' },
  '.cm-foldPlaceholder': {
    background: '#e5e7eb',
    border: '1px solid #d1d5db',
    borderRadius: '3px',
    color: '#6b7280',
    padding: '0 4px',
  },
  // XML token colors
  '.cm-tag': { color: '#1d4ed8' },
  '.cm-tagName': { color: '#1d4ed8', fontWeight: '600' },
  '.cm-attributeName': { color: '#7c3aed' },
  '.cm-attributeValue': { color: '#0f766e' },
  '.cm-punctuation': { color: '#9ca3af' },
  '.cm-angleBracket': { color: '#9ca3af' },
  '.cm-comment': { color: '#9ca3af', fontStyle: 'italic' },
  // highlight /dict/ values
  '.cm-string': { color: '#0f766e' },
})

// ── editor ready / update ──────────────────────────────────────
const onEditorReady = ({ view }: { view: EditorView }) => {
  editorViewRef.value = view
}

const onEditorUpdate = () => { /* handled by v-model */ }

// ── fold / unfold ──────────────────────────────────────────────
const doFoldAll = () => {
  const view = editorViewRef.value
  if (view) foldAll(view)
}
const doUnfoldAll = () => {
  const view = editorViewRef.value
  if (view) unfoldAll(view)
}

// ── wrap selection ─────────────────────────────────────────────
const wrapSelection = (tag: string) => {
  const view = editorViewRef.value
  if (!view) return
  const { from, to } = view.state.selection.main
  const selected = view.state.sliceDoc(from, to)
  const wrapped = `<${tag}>${selected}</${tag}>`
  view.dispatch({
    changes: { from, to, insert: wrapped },
    selection: { anchor: from + tag.length + 2, head: from + tag.length + 2 + selected.length },
  })
  view.focus()
}

// ── link panel ─────────────────────────────────────────────────
const showLinkPanel = ref(false)
const linkId = ref('')
const linkDisplay = ref('')
const idInputRef = ref<HTMLInputElement | null>(null)
const recentLinks = ref<{ id: string; display: string }[]>([])

const UUID_RE = /[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/i

const handleIdPaste = (e: ClipboardEvent) => {
  const text = e.clipboardData?.getData('text') ?? ''
  const match = text.match(UUID_RE)
  linkId.value = match ? match[0] : text
}

const onLinkFieldInput = () => { /* reactivity handles preview */ }

const insertLink = () => {
  const view = editorViewRef.value
  if (!view || !linkId.value) return
  const { from, to } = view.state.selection.main
  const display = linkDisplay.value || view.state.sliceDoc(from, to)
  const tag = `<ref target="/dict/${linkId.value}">${display}</ref>`
  view.dispatch({ changes: { from, to, insert: tag } })
  view.focus()

  const entry = { id: linkId.value, display: display || linkId.value.slice(0, 8) + '…' }
  if (!recentLinks.value.find(r => r.id === entry.id)) {
    recentLinks.value.unshift(entry)
    if (recentLinks.value.length > 6) recentLinks.value.pop()
  }

  linkId.value = ''
  linkDisplay.value = ''
  showLinkPanel.value = false
}

const fillRecent = (r: { id: string; display: string }) => {
  linkId.value = r.id
  linkDisplay.value = r.display.endsWith('…') ? '' : r.display
  idInputRef.value?.focus()
}

// expose fold/unfold for parent if needed
defineExpose({ foldAll: doFoldAll, unfoldAll: doUnfoldAll })
</script>

<style scoped>
/* ── Root ──────────────────────────────────────────────────── */
.gxml-root {
  border: 1px solid #d6d3cd;
  border-radius: 10px;
  overflow: hidden;
  background: #fafaf9;
  font-family: inherit;
}

/* ── Toolbar ───────────────────────────────────────────────── */
.gxml-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 10px;
  background: #f3f2ef;
  border-bottom: 1px solid #e5e5e2;
  gap: 8px;
  flex-wrap: wrap;
}

.gxml-toolbar__title {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: .07em;
  text-transform: uppercase;
  color: #78716c;
}

.gxml-toolbar__actions {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-wrap: wrap;
}

.gtbtn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  font-size: 12px;
  font-weight: 500;
  color: #44403c;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 5px;
  cursor: pointer;
  transition: background .12s, border-color .12s, color .12s;
  line-height: 1.5;
}
.gtbtn:hover      { background: #e8e5df; border-color: #d4d0ca; }
.gtbtn--active    { background: #dbeafe; border-color: #93c5fd; color: #1d4ed8; }

.gtbtn-sep {
  width: 1px; height: 16px;
  background: #d4d0ca;
  margin: 0 3px;
}

.gxml-badge {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 99px;
}
.gxml-badge--ok  { background: #dcfce7; color: #15803d; }
.gxml-badge--err { background: #fee2e2; color: #b91c1c; }

/* ── Link panel ────────────────────────────────────────────── */
.gxml-link-panel {
  background: #eff6ff;
  border-bottom: 1px solid #bfdbfe;
  padding: 14px 16px 12px;
}

.gxml-link-panel__heading {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: .05em;
  text-transform: uppercase;
  color: #1e40af;
  margin: 0 0 12px;
}

.gxml-link-fields {
  display: grid;
  grid-template-columns: 1fr 200px;
  gap: 10px;
  margin-bottom: 10px;
}

.gxml-link-field { display: flex; flex-direction: column; gap: 4px; }
.gxml-link-field--wide { /* just takes the 1fr */ }

.gxml-field-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: .05em;
  color: #3b82f6;
}

.gxml-field-prefix-input {
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #93c5fd;
  border-radius: 6px;
  overflow: hidden;
}

.gxml-field-prefix {
  padding: 0 8px;
  font-size: 12px;
  font-family: 'JetBrains Mono', 'Fira Mono', monospace;
  color: #6b7280;
  background: #eff6ff;
  border-right: 1px solid #bfdbfe;
  white-space: nowrap;
  line-height: 32px;
  flex-shrink: 0;
}

.gxml-input {
  border: 1px solid #93c5fd;
  border-radius: 6px;
  background: #fff;
  padding: 0 10px;
  height: 32px;
  font-size: 13px;
  color: #1e293b;
  outline: none;
  width: 100%;
  transition: box-shadow .15s;
}
.gxml-input:focus { box-shadow: 0 0 0 3px #bfdbfe; }

.gxml-field-prefix-input .gxml-input {
  border: none;
  border-radius: 0;
  flex: 1;
  min-width: 0;
}
.gxml-field-prefix-input .gxml-input:focus { box-shadow: none; }

.gxml-input--mono { font-family: 'JetBrains Mono', 'Fira Mono', monospace; font-size: 12px; color: #1e40af; }
.gxml-input--tangut { font-size: 17px; }

.gxml-link-preview {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 7px 10px;
  background: #fff;
  border: 1px dashed #93c5fd;
  border-radius: 6px;
  margin-bottom: 10px;
}
.gxml-link-preview__label {
  font-size: 11px; font-weight: 700; color: #6b7280;
  white-space: nowrap; padding-top: 1px;
}
.gxml-link-preview__code {
  font-size: 12px;
  font-family: 'JetBrains Mono', 'Fira Mono', monospace;
  color: #1e40af;
  word-break: break-all;
}

.gxml-link-panel__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
}

.gxml-paste-hint {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  color: #6b7280;
  margin: 0;
  flex: 1;
}

.gxml-link-panel__btns { display: flex; gap: 6px; }

.gxml-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 14px;
  font-size: 13px;
  font-weight: 600;
  border-radius: 6px;
  cursor: pointer;
  transition: background .13s;
}
.gxml-btn--ghost {
  background: transparent;
  border: 1px solid #d1d5db;
  color: #374151;
}
.gxml-btn--ghost:hover { background: #f3f4f6; }
.gxml-btn--primary {
  background: #1d4ed8;
  border: 1px solid #1d4ed8;
  color: #fff;
}
.gxml-btn--primary:hover:not(:disabled) { background: #1e40af; }
.gxml-btn--primary:disabled { opacity: .4; cursor: not-allowed; }

.gxml-recents {
  display: flex;
  align-items: center;
  gap: 6px;
  padding-top: 10px;
  flex-wrap: wrap;
}
.gxml-recents__label {
  font-size: 10px; font-weight: 700;
  letter-spacing: .07em; text-transform: uppercase;
  color: #6b7280;
}
.gxml-recent-chip {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  font-size: 13px;
  background: #fff;
  border: 1px solid #bfdbfe;
  border-radius: 99px;
  color: #1d4ed8;
  cursor: pointer;
  transition: background .12s;
}
.gxml-recent-chip:hover { background: #dbeafe; }

.gxml-error-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: #fef2f2;
  border-top: 1px solid #fca5a5;
  font-size: 12px;
  color: #991b1b;
  font-family: 'JetBrains Mono', 'Fira Mono', monospace;
}
</style>

<script lang="ts">
import { defineComponent, h } from 'vue'

const iconProps = { width: '14', height: '14', viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': '1.8', 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'aria-hidden': 'true' }
const svg = (paths: string[]) => defineComponent({ })
</script>