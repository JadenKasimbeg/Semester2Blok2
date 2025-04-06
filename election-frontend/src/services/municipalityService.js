import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

export const getMunList = (level = 'municipal') => {
    return axios.get(`${BASE_URL}/municipal/parties`, {
        params: { level }
    });
};
