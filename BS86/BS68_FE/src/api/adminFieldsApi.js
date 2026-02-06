import axiosClient from './axiosClient';

export default {
    getPending: () => axiosClient.get('/api/admin/fields/pending'),
    approve: (id) => axiosClient.post(`/api/admin/fields/${id}/approve`),
    reject: (id) => axiosClient.post(`/api/admin/fields/${id}/reject`)
};
