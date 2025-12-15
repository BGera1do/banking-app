import { authApi } from "./client";

export const authService = {
  login: async (credentials) => {
    const response = await authApi.post(
      "/api/auth/login",
      credentials
    );
    return response.data.data;
  },

  logout: async () => {
    try {
      await authApi.post("/api/auth/logout");
    } finally {
      localStorage.removeItem("accessToken");
      localStorage.removeItem("refreshToken");
      localStorage.removeItem("user");
    }
  },

  refreshToken: async (refreshToken) => {
    const response = await authApi.post(
      "/api/auth/refresh",
      { refreshToken }
    );
    return response.data.data;
  },

  changePassword: async (currentPassword, newPassword) => {
    await authApi.put("/api/auth/password", { currentPassword, newPassword });
  },
};
