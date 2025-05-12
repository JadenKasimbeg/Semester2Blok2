import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

// Get parties by level (national, municipal, etc.)
export const getParties = (level = 'national') => {
    return axios.get(`${BASE_URL}/${level}/parties`, {
        params: { level }
    });
};

// Get all contests
export const getContests = () => {
    return axios.get(`${BASE_URL}/contests`);
};
