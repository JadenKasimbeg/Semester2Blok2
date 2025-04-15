import {createRouter, createWebHistory} from 'vue-router';
import HomePage from '@/pages/HomePage.vue';
import PartyPage from '@/pages/PartyPage.vue';
import PartyDetailPage from "@/pages/PartyDetailPage.vue";
import ConstituencyPage from "@/pages/ConstituencyPage.vue";

const routes = [
    {
        path: '/',
        name: 'Home',
        component: HomePage
    },
    {
        path: '/parties',
        name: 'Parties',
        component: PartyPage
    },
    {
        path: '/parties/:id',
        name: 'PartyDetail',
        component: PartyDetailPage
    },
    {
        path: '/constituency',
        name: 'constituency',
        component: ConstituencyPage
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
