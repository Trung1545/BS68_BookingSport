
import axiosClient from "./axiosClient";

export const authApi = {
    login(body) {
        return axiosClient.post("/api/auth/login", body).then(r => r.data);
    },
    registerOwner(body) {
        return axiosClient.post("/api/auth/register/owner", body).then(r => r.data);
    },
    registerCustomer(body) {
        return axiosClient.post("/api/auth/register/customer", body).then(r => r.data);
    },
};
