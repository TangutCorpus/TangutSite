export interface User {
    id: string;
    username: string;
    email: string;
    displayName: string;
    avatarUrl?: string;
    biography?: string;
    roles?: string[];
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface SignupRequest {
    email: string;
    username: string;
    password: string;
    avatarUrl?: string;
    displayName?: string;
    biography?: string;
}

export interface UploadResponse {
    id: string;
}

export interface Text {
    id: string;
    title: string;
    metadata: string;
    pageIds: string[];
}

export interface TextPage {
    id: string;
    textId: string;
    imagesIDs: string[];
    pageNumber: number;
    pureText: string;
    glossedTextXML: string;
    translationsXML: string;
}

export interface TextRequest {
    title: string;
    metadata?: string;
    pageIds?: string[];
}

export interface TextPageRequest {
    textId: string;
    imagesIDs?: string[];
    pageNumber: number;
    pureText: string;
    glossedTextXML: string;
    translationsXML: string;
}

export enum UserRoles {
    EDITOR,
    MODERATOR,
    ADMIN,
}

export interface DictionaryArticleRequest {
    character: string
    unicodeCode: string
    details: string
    corpusExamples: string
    gallery: string
}

export interface DictionaryArticle {
    id: string
    character: string
    unicodeCode: string
    details: string
    corpusExamples: string
    gallery: string
}

export interface DictionaryItem {
    id: string;
    name: string;
    abbreviation: string;
}

export interface ArticleParsedDetails {
    elements: Array<{ char: string; ref: string; usage: 'semantic' | 'phonetic' | 'chinese_phonetic' | 'other' }>;
    reconstructions: Array<{ value: string; type: 'main' | 'obsolete' }>;
    dictPages: Array<{ dictId: string; page: string }>;
    raw: {
        unicodeRadical: string;
        unicodeStrokes: string;
        totalStrokes: string;
        initialsTonesRhymes: Array<{ dictId: string; value: string }>;
        fanqie: string;
        structureAnalysis: string;
        chineseChars: string;
        tibetanSyllables: string;
        sanskritSyllables: string;
        cognates: string;
    };
}

export interface GalleryImage {
    imageId: string;
    isPrimary: boolean;
}

export interface GalleryTextGroup {
    textName: string;
    images: GalleryImage[];
}

export interface CompoundWord {
    word: string;
    translation: string;
}

export interface ParsedGalleryImage {
    imageId: string
    isPrimary: boolean
    comment: string
}

export interface ParsedGalleryTextGroup {
    textName: string
    images: ParsedGalleryImage[]
}

export interface ParsedGallery {
    textGroups: ParsedGalleryTextGroup[]
    compoundWords: { word: string; translation: string }[]
}

export interface CorpusExample {
    textId: string;
    tangutText: string;
    translation: string;
}

export interface ParsedExamples {
    items: CorpusExample[];
}

export interface DictionaryReferenceRequest {
    name: String
    abbreviation: String
    version: String
}

export interface DictionaryReference {
    id: string
    name: String
    abbreviation: String
    version: String
}