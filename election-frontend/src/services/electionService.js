import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

export const getParties = (level = 'national') => {
    return axios.get(`${BASE_URL}/national/parties`, {
        params: { level }
    });
};

export const getAllResidences = () => {
    return axios.get(`${BASE_URL}/national/residences`).then(res => res.data)
};

export const getVotesPerResidence = (residenceName) => {
    return axios.get(`${BASE_URL}/national/residences/${residenceName}/votes`);

};

export const compareParties = (level, party1, party2) => {
    return axios.get(`${BASE_URL}/compare`, {
        params: { level, party1, party2 }
    }).then(res => res.data)
}

