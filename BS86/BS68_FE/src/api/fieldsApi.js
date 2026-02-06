import axiosClient from "./axiosClient";

export const fieldsApi = {
  // GET /api/public/fields/map
  getMapMarkers(params) {
    return axiosClient
      .get("/api/public/fields/map", { params })
      .then((res) => res.data);
  },

  // POST /api/owner/fields
  createField(body) {
    return axiosClient.post("/api/owner/fields", body).then((res) => res.data);
  },
};
