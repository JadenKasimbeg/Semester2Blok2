import {createRouter, createWebHistory} from 'vue-router';
import HomePage from '@/pages/HomePage.vue';
import PartyPage from '@/pages/PartyPage.vue';
import PartyDetailPage from "@/pages/PartyDetailPage.vue";
import ConstituencyPage from "@/pages/ConstituencyPage.vue";
import ConstituencyPartyDetailPage from "@/components/ConstituencyPartyDetailPage.vue";
import ProvinceVotes from "@/pages/ProvinceVotes.vue";
import ProvinceCandidateVotes from "@/components/ProvinceCandidateVotes.vue";
import MunicipalitySearch from "@/components/MunicipalitySearch.vue";
import MunicipalCandidates from "@/components/MunicipalCandidates.vue";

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
    },
    {
        path: '/constituency/:contestName/:affiliationId/:registeredName',
        name: 'ConstituencyPartyDetail',
        component: ConstituencyPartyDetailPage,
        props: true
    },
    {
        path: '/province/votes',
        name: 'ProvinceVotes',
        component: ProvinceVotes,
        props: true
    },
    {
        path: '/province/:provinceName/:affiliationId/:registeredName',
        name: 'ProvinceCandidateVotes',
        component: ProvinceCandidateVotes,
        props: true
    },
    {
        path: '/municipality-search',
        name: 'MunicipalitySearch',
        component: MunicipalitySearch
    },
    {
        path: '/municipality/:MunicipalName/:affiliationId/:registeredName',
        name: 'MunicipalPartyDetail',
        component: MunicipalCandidates,
        props: true
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
