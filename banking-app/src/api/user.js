import { userApi } from "./client";

export const userService = {
  // Current user
  getCurrentUser: async () => {
    const response = await userApi.get("/api/users/me");
    return response.data.data;
  },

  updateCurrentUser: async (data) => {
    const response = await userApi.put("/api/users/me", data);
    return response.data.data;
  },

  // Admin - Banker management
  createBanker: async (data) => {
    const response = await userApi.post("/api/admin/bankers", data);
    return response.data.data;
  },

  getBankers: async () => {
    const response = await userApi.get("/api/admin/bankers");
    return response.data.data;
  },

  getBankerById: async (id) => {
    const response = await userApi.get(`/api/admin/bankers/${id}`);
    return response.data.data;
  },

  updateBanker: async (id, data) => {
    const response = await userApi.put(`/api/admin/bankers/${id}`, data);
    return response.data.data;
  },

  deleteBanker: async (id) => {
    await userApi.delete(`/api/admin/bankers/${id}`);
  },

  // Banker - Client management
  createClient: async (data) => {
    const response = await userApi.post("/api/banker/clients", data);
    return response.data.data;
  },

  getClients: async () => {
    const response = await userApi.get("/api/banker/clients");
    return response.data.data;
  },

  getClientById: async (id) => {
    const response = await userApi.get(`/api/banker/clients/${id}`);
    return response.data.data;
  },

  updateClient: async (id, data) => {
    const response = await userApi.put(`/api/banker/clients/${id}`, data);
    return response.data.data;
  },

  deleteClient: async (id) => {
    await userApi.delete(`/api/banker/clients/${id}`);
  },
};
