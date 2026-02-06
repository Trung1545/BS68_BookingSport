import axiosClient from './axiosClient';

const adminOwnersApi = {
    // BE trả ApiResponse { message, data }
    getPending: async () => {
        const res = await axiosClient.get(
            '/api/admin/owners/verifications/pending'
        );
        return res.data?.data || [];
    },

    approve: (verificationId) =>
        axiosClient.post(
            `/api/admin/owners/verifications/${verificationId}/approve`
        ),

    reject: (verificationId) =>
        axiosClient.post(
            `/api/admin/owners/verifications/${verificationId}/reject`
        )
};

export default adminOwnersApi;
