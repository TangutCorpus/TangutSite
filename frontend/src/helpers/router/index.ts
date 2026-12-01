import {createRouter, createWebHistory} from 'vue-router'
import HomePage from '@/pages/HomePage/HomePage.vue'
import NotFoundPage from '@/pages/NotFoundPage/NotFoundPage.vue'
import AboutPage from '@/pages/AboutPage/AboutPage.vue'
import TextPage from '@/pages/TextPage/TextPage.vue'
import UserPage from '@/pages/UserPage/UserPage.vue'
import LibraryPage from '@/pages/MainLibraryPage/MainLibraryPage.vue'
import TextFragmentPage from '@/pages/TextFragmentPage/TextFragmentPage.vue'
import UserEditPage from '@/pages/UserEditPage/UserEditPage.vue'
import TextEditPage from '@/pages/TextEditPage/TextEditPage.vue'
import SearchResultPage from '@/pages/SearchResultPage/SearchResultPage.vue'
import TextFragmentEditPage from '@/pages/TextFragmentEditPage/TextFragmentEditPage.vue'
import DictionaryArticlePage from "@/pages/DictionaryArticlePage/DictionaryArticlePage.vue";
import DictionaryArticleEditPage from "@/pages/DictionaryArticleEditPage/DictionaryArticleEditPage.vue";
import DictionaryPage from "@/pages/DictionaryPage/DictionaryPage.vue";
import AdminUsersPage from "@/pages/AdminUsersPage/AdminUsersPage.vue";
import AdminTextsPage from "@/pages/AdminTextsPage/AdminTextsPage.vue";
import AdminTextPagesPage from "@/pages/AdminTextPagesPage/AdminTextPagesPage.vue";
import AdminDictionaryArticlesPage from "@/pages/AdminDictionaryArticlesPage/AdminDictionaryArticlesPage.vue";

const routes = [
    {path: '/', component: HomePage},
    {path: '/search', component: SearchResultPage},

    {path: '/user/:id', component: UserPage},
    {path: '/user/:id/edit', component: UserEditPage},

    {path: '/text/add', component: TextEditPage},
    {path: '/text/:id', component: TextPage},
    {path: '/text/:id/edit', component: TextEditPage},

    {path: '/page/add', component: TextFragmentEditPage},
    {path: '/page/:id', component: TextFragmentPage},
    {path: '/page/:id/edit', component: TextFragmentEditPage},

    {path: '/dict/add', component: DictionaryArticleEditPage},
    {path: '/dict/:id', component: DictionaryArticlePage},
    {path: '/dict/:id/edit', component: DictionaryArticleEditPage},
    {path: '/dict/', component: DictionaryPage},

    {path: '/user/:id', component: UserPage},
    {path: '/user/:id/edit', component: UserEditPage},
    {path: '/library', component: LibraryPage},
    {path: '/about', component: AboutPage},

    {path: '/admin/users', component: AdminUsersPage},
    {path: '/admin/texts', component: AdminTextsPage},
    {path: '/admin/pages', component: AdminTextPagesPage},
    {path: '/admin/dicts', component: AdminDictionaryArticlesPage},

    {path: '/:pathMatch(.*)*', component: NotFoundPage},
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
