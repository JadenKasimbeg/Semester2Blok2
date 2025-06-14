import { createRouter, createWebHistory } from 'vue-router';
import HomePage from '@/pages/HomePage.vue';
import PartyPage from '@/pages/PartyPage.vue';
import PartyDetailPage from "@/pages/PartyDetailPage.vue";
import ConstituencyPage from "@/pages/ConstituencyPage.vue";
import ConstituencyPartyDetailPage from "@/components/ConstituencyPartyDetailPage.vue";
import ProvinceVotes from "@/pages/ProvinceVotes.vue";
import ProvinceCandidateVotes from "@/components/ProvinceCandidateVotes.vue";
import ComparePage from "@/pages/ComparePage.vue";
import MunicipalitySearch from "@/components/MunicipalitySearch.vue";
import MunicipalCandidates from "@/components/MunicipalCandidates.vue";
import ComparePartiesConstituency from "@/pages/ComparePartiesConstituency.vue";
import ForumPage from "@/pages/ForumPage.vue";
import LoginPage from "@/pages/LoginPage.vue";
import ReportingStations from "@/pages/ReportingStations.vue";
import MunicipalityPage from "@/pages/MunicipalityPage.vue";
import RegisterPage from "@/pages/RegisterPage.vue";


const routes = [
    {
        path: '/home',
        name: 'home',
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
        component: MunicipalityPage
    },
    {
        path: '/municipality/:municipalName/:affiliationId/:registeredName',
        name: 'MunicipalCandidates',
        component: MunicipalCandidates,
        props: true
    },

    {
        path: '/compare',
        name: 'ComparePage',
        component: ComparePage,
        props: true
    },
    {
        path: `/compare-constituency`,
        name: 'ComparePartiesConstituency',
        component: ComparePartiesConstituency,
        props: true
    },

    {
        path: '/register',
        name: 'Register',
        component: RegisterPage
    },

    {
        path: '/forum',
        name: 'Forum',
        component: ForumPage
    },

    {
        path: '/login',
        name: 'Login',
        component: LoginPage,
        props:true
    },
    {
        path: '/stations',
        name: 'ReportingStations',
        component: ReportingStations,
        props: true
    },

    {
        path: '/select-residence',
        name: 'SelectResidence',
        component: () => import('@/pages/SelectResidencePage.vue')
    }


];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
