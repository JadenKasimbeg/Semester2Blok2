import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

export const getParties = (level = 'national') => {
    return axios.get(`${BASE_URL}/national/parties`, {
        params: { level }
    });
};

export const getPartiesMunicipal = (level = 'municipal') => {
    return axios.get(`${BASE_URL}/municipal/parties` , {
        params: { level }
        });
};
