import { createRouter, createWebHistory } from 'vue-router';
import HomePage from '@/pages/HomePage.vue';
import PartyPage from '@/pages/PartyPage.vue';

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
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
