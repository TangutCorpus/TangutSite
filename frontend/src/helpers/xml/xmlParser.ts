import {ArticleParsedDetails, ParsedExamples, ParsedGallery} from "@/helpers/http/interfaces";

const escapeXml = (value: string = '') =>
    value
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&apos;')

export function parseXmlComment(xmlString) {
    const parser = new DOMParser()
    const xmlDoc = parser.parseFromString(xmlString, 'application/xml')
    const sections = {}

    xmlDoc.documentElement.childNodes.forEach(section => {
        if (section.nodeType === 1) {
            const sectionName = section.nodeName
            sections[sectionName] = {}

            section.childNodes.forEach(field => {
                if (field.nodeType === 1) {
                    sections[sectionName][field.nodeName] = field.textContent
                }
            })
        }
    })

    return sections
}

function parseTranslationsXML(xmlString: string): { lang: string; text: string }[] {
    if (!xmlString || xmlString === '""' || xmlString === 'null') {
        return [];
    }

    let cleanXml = xmlString;
    if (cleanXml.startsWith('"') && cleanXml.endsWith('"')) {
        try {
            cleanXml = JSON.parse(cleanXml);
        } catch (e) {
            cleanXml = cleanXml.substring(1, cleanXml.length - 1).replace(/\\"/g, '"');
        }
    }
    if (!cleanXml || cleanXml === '""') return [];
    const parser = new DOMParser()
    const xmlDoc = parser.parseFromString(cleanXml, 'application/xml')
    const translations: { lang: string; text: string }[] = [];

    xmlDoc.querySelectorAll('translation').forEach(node => {
        const lang = node.getAttribute('lang')
        const text = node.textContent.trim() || ""
        if (lang) {
            translations.push({ lang, text });
        }
    })

    return translations
}

export default parseTranslationsXML
export function buildTranslationsXML(translations: { lang: string; text: string }[]) {
    const xmlDoc = document.implementation.createDocument('', '', null);
    const root = xmlDoc.createElement('translations');

    translations.forEach(t => {
        const node = xmlDoc.createElement('translation');
        node.setAttribute('lang', t.lang);
        node.textContent = t.text.replace(/\n/g, ' ');
        root.appendChild(node);
    });

    xmlDoc.appendChild(root);
    return new XMLSerializer().serializeToString(xmlDoc);
}

export function parseArticleDetailsXml(xmlString: string | null): ArticleParsedDetails {
    const defaultState: ArticleParsedDetails = {
        elements: [], reconstructions: [], dictPages: [],
        raw: { unicodeRadical: '', unicodeStrokes: '', totalStrokes: '', initialsTonesRhymes: [], fanqie: '', structureAnalysis: '', chineseChars: '', tibetanSyllables: '', sanskritSyllables: '', cognates: '' }
    };

    if (!xmlString) return defaultState;

    try {
        const parser = new DOMParser();
        const doc = parser.parseFromString(xmlString, 'text/xml');

        return {
            elements: Array.from(doc.querySelectorAll('elements > element')).map(el => ({
                char: el.textContent || '',
                ref: el.getAttribute('ref') || '',
                usage: (el.getAttribute('usage') as any) || 'other'
            })),
            reconstructions: Array.from(doc.querySelectorAll('reconstructions > recon')).map(el => ({
                value: el.textContent || '',
                type: (el.getAttribute('type') as 'main' | 'obsolete') || 'main'
            })),
            dictPages: Array.from(doc.querySelectorAll('dictPages > dict')).map(el => ({
                dictId: el.getAttribute('id') || '',
                page: el.getAttribute('page') || ''
            })),
            raw: {
                unicodeRadical: doc.querySelector('raw > unicodeRadical')?.textContent || '',
                unicodeStrokes: doc.querySelector('raw > unicodeStrokes')?.textContent || '',
                totalStrokes: doc.querySelector('raw > totalStrokes')?.textContent || '',
                initialsTonesRhymes: Array.from(doc.querySelectorAll('raw > initialsTonesRhymes > item')).map(el => ({
                    dictId: el.getAttribute('dictId') || '',
                    value: el.textContent || ''
                })),
                fanqie: doc.querySelector('raw > fanqie')?.textContent || '',
                structureAnalysis: doc.querySelector('raw > structureAnalysis')?.textContent || '',
                chineseChars: doc.querySelector('raw > chineseChars')?.textContent || '',
                tibetanSyllables: doc.querySelector('raw > tibetanSyllables')?.textContent || '',
                sanskritSyllables: doc.querySelector('raw > sanskritSyllables')?.textContent || '',
                cognates: doc.querySelector('raw > cognates')?.textContent || ''
            }
        };
    } catch (e) {
        console.error("XML Parse error", e);
        return defaultState;
    }
}

export function buildArticleDetailsXml(details: ArticleParsedDetails): string {
    let xml = `<details>\n`;
    xml += `  <elements>\n${details.elements.map(e => `    <element ref="${e.ref}" usage="${e.usage}">${e.char}</element>`).join('\n')}\n  </elements>\n`;
    xml += `  <reconstructions>\n${details.reconstructions.map(r => `    <recon type="${r.type}">${r.value}</recon>`).join('\n')}\n  </reconstructions>\n`;
    xml += `  <dictPages>\n${details.dictPages.map(d => `    <dict id="${d.dictId}" page="${d.page}"/>`).join('\n')}\n  </dictPages>\n`;
    xml += `  <raw>\n`;
    xml += `    <unicodeRadical>${details.raw.unicodeRadical}</unicodeRadical>\n`;
    xml += `    <unicodeStrokes>${details.raw.unicodeStrokes}</unicodeStrokes>\n`;
    xml += `    <totalStrokes>${details.raw.totalStrokes}</totalStrokes>\n`;
    xml += `    <initialsTonesRhymes>\n${details.raw.initialsTonesRhymes.map(itr => `      <item dictId="${itr.dictId}">${itr.value}</item>`).join('\n')}\n    </initialsTonesRhymes>\n`;
    xml += `    <fanqie>${details.raw.fanqie}</fanqie>\n`;
    xml += `    <structureAnalysis>${details.raw.structureAnalysis}</structureAnalysis>\n`;
    xml += `    <chineseChars>${details.raw.chineseChars}</chineseChars>\n`;
    xml += `    <tibetanSyllables>${details.raw.tibetanSyllables}</tibetanSyllables>\n`;
    xml += `    <sanskritSyllables>${details.raw.sanskritSyllables}</sanskritSyllables>\n`;
    xml += `    <cognates>${details.raw.cognates}</cognates>\n`;
    xml += `  </raw>\n</details>`;
    return xml;
}

export function parseGalleryXml(xmlString: string | null): ParsedGallery {
    const defaultState: ParsedGallery = { textGroups: [], compoundWords: [] }
    if (!xmlString) return defaultState

    try {
        const parser = new DOMParser()
        const doc = parser.parseFromString(xmlString, 'text/xml')

        const textGroups = Array.from(doc.querySelectorAll('gallery > textGroups > group')).map(groupEl => {
            const images = Array.from(groupEl.querySelectorAll('image')).map(imgEl => ({
                imageId: imgEl.getAttribute('id') || '',
                isPrimary: imgEl.getAttribute('primary') === 'true',
                comment: imgEl.getAttribute('comment') || imgEl.querySelector('comment')?.textContent?.trim() || ''
            }))

            return {
                textName: groupEl.getAttribute('name') || 'Неизвестный текст',
                images
            }
        })

        const compoundWords = Array.from(doc.querySelectorAll('gallery > compoundWords > word')).map(wordEl => ({
            word: wordEl.textContent || '',
            translation: wordEl.getAttribute('translation') || ''
        }))

        return { textGroups, compoundWords }
    } catch (e) {
        console.error('Gallery XML Parse error', e)
        return defaultState
    }
}
export function buildGalleryXml(gallery: ParsedGallery): string {
    let xml = `<gallery>\n`

    xml += `  <textGroups>\n`
    gallery.textGroups.forEach(group => {
        xml += `    <group name="${escapeXml(group.textName)}">\n`
        group.images.forEach(img => {
            xml += `      <image id="${escapeXml(img.imageId)}" primary="${img.isPrimary}" comment="${escapeXml(img.comment || '')}" />\n`
        })
        xml += `    </group>\n`
    })
    xml += `  </textGroups>\n`

    xml += `  <compoundWords>\n`
    gallery.compoundWords.forEach(cw => {
        xml += `    <word translation="${escapeXml(cw.translation)}">${escapeXml(cw.word)}</word>\n`
    })
    xml += `  </compoundWords>\n`

    xml += `</gallery>`
    return xml
}

export function parseCorpusExamplesXml(xmlString: string | null): ParsedExamples {
    const defaultState: ParsedExamples = { items: [] };
    if (!xmlString) return defaultState;

    try {
        const parser = new DOMParser();
        const doc = parser.parseFromString(xmlString, 'text/xml');

        const items = Array.from(doc.querySelectorAll('examples > example')).map(exEl => ({
            textId: exEl.getAttribute('textId') || '',
            tangutText: exEl.querySelector('tangut')?.textContent || '',
            translation: exEl.querySelector('translation')?.textContent || ''
        }));

        return { items };
    } catch (e) {
        console.error("Corpus Examples XML Parse error", e);
        return defaultState;
    }
}

export function buildCorpusExamplesXml(examples: ParsedExamples): string {
    let xml = `<examples>\n`;
    examples.items.forEach(ex => {
        xml += `  <example textId="${ex.textId}">\n`;
        xml += `    <tangut>${ex.tangutText}</tangut>\n`;
        xml += `    <translation>${ex.translation}</translation>\n`;
        xml += `  </example>\n`;
    });
    xml += `</examples>`;
    return xml;
}