import { transactionApi } from "./client";

export const accountService = {
  // Client endpoints
  requestAccount: async () => {
    const response = await transactionApi.post("/api/accounts/request");
    return response.data.data;
  },

  getMyAccounts: async () => {
    const response = await transactionApi.get("/api/accounts");
    return response.data.data;
  },

  getAccountById: async (id) => {
    const response = await transactionApi.get(`/api/accounts/${id}`);
    return response.data.data;
  },

  getAccountsAvailableForDebitCard: async () => {
    const response = await transactionApi.get(
      "/api/accounts/available-for-debit-card"
    );
    return response.data.data;
  },

  // Banker endpoints
  getAllAccounts: async () => {
    const response = await transactionApi.get("/api/banker/accounts");
    return response.data.data;
  },

  getPendingAccountRequests: async () => {
    const response = await transactionApi.get("/api/banker/account-requests");
    return response.data.data;
  },

  reviewAccountRequest: async (id, data) => {
    if (data.approved) {
      const response = await transactionApi.put(
        `/api/banker/account-requests/${id}/approve`,
        { notes: data.rejectionReason || "" }
      );
      return response.data.data;
    } else {
      await transactionApi.put(`/api/banker/account-requests/${id}/reject`, {
        notes: data.rejectionReason || "",
      });
    }
  },
};

export const cardService = {
  // Client endpoints
  requestDebitCard: async (data) => {
    const response = await transactionApi.post(
      "/api/cards/request/debit",
      data
    );
    return response.data.data;
  },

  requestCreditCard: async (data) => {
    const response = await transactionApi.post(
      "/api/cards/request/credit",
      data
    );
    return response.data.data;
  },

  getMyCards: async () => {
    const response = await transactionApi.get("/api/cards");
    return response.data.data;
  },

  getCardById: async (id) => {
    const response = await transactionApi.get(`/api/cards/${id}`);
    return response.data.data;
  },

  // Banker endpoints
  getPendingCardRequests: async () => {
    const response = await transactionApi.get("/api/banker/card-requests");
    return response.data.data;
  },

  reviewCardRequest: async (id, data) => {
    if (data.approved) {
      const response = await transactionApi.put(
        `/api/banker/card-requests/${id}/approve`,
        { creditLimit: data.creditLimit }
      );
      return response.data.data;
    } else {
      await transactionApi.put(`/api/banker/card-requests/${id}/reject`, {
        notes: data.rejectionReason,
      });
    }
  },
};

export const transactionService = {
  // Client endpoints
  transfer: async (data) => {
    const response = await transactionApi.post("/api/transactions", data);
    return response.data.data;
  },

  getMyTransactions: async () => {
    const response = await transactionApi.get("/api/transactions");
    return response.data.data;
  },

  getTransactionById: async (id) => {
    const response = await transactionApi.get(`/api/transactions/${id}`);
    return response.data.data;
  },

  getTransactionsByAccount: async (accountId) => {
    const response = await transactionApi.get(
      `/api/transactions/account/${accountId}`
    );
    return response.data.data;
  },

  // Banker endpoints
  getAllTransactions: async () => {
    const response = await transactionApi.get("/api/banker/transactions");
    return response.data.data;
  },
};
