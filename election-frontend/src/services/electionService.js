import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_BASE_URL;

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


// ✅ Haal alle kieskringgegevens op
export const getConstituencies = () => {
    return axios.get(`${BASE_URL}/constituency`)
}

export const getUniqueContests = () => {
    return axios.get(`${BASE_URL}/constituency/unique-constituency`);
};


// ✅ Haal totaalstemmen per partij (voor alle kieskringen)
export const getTotalPartyVotesPerConstituency = () => {
    return axios.get(`${BASE_URL}/constituency/party-totals`)
}

// ✅ Haal kandidaten van een partij in een bepaalde kieskring
export const getConstituencyCandidates = (contestName, affiliationId) => {
    return axios.get(`${BASE_URL}/constituency/candidates`, {
        params: { contestName, affiliationId }
    })
}

// ✅ Eventueel: Provincie kandidaten ophalen
export const getProvinceCandidates = (provinceName, affiliationId) => {
    return axios.get('http://localhost:8080/province/candidates', {
        params: { province: provinceName, affiliationId }
    })
}

export const getProvinceVotes = () => {
    return axios.get(`${BASE_URL}/province/votes`);
};

// ✅ Totaalstemmen per partij (over alle provincies)
export const getTotalPartyVotesPerProvince = () => {
    return axios.get(`${BASE_URL}/province/party-totals`);
};

export const compareConstituencyParties = (contestName, registeredName1, registeredName2) => {
    return axios.get(`${BASE_URL}/compare-constituency`, {
        params: { contestName, registeredName1, registeredName2 }
    }).then(res => res.data);
};

export const getAllReportingStations = () => {
    return axios.get(`${BASE_URL}/stations/merged`)
    };




