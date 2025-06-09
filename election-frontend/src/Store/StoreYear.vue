import { ref } from 'vue';

const selectedYear = ref('TK2023'); // default

export function useYearStore() {
    return {
        selectedYear
    };
}
