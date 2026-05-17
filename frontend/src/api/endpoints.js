// src/api/endpoints.js
export const ENDPOINTS = {
  CUSTOMERS: {
    ALL: "/api/customers/all",
    BY_ID: (id) => `/api/customers/${id}`,
    UPDATE: (id) => `/api/customers/${id}`,
    KYC: (id) => `/api/customers/${id}/kyc`, 
  },
  ACCOUNTS: {
    ALL: "/accounts",
    BY_ID: (id) => `/accounts/${id}`,
    BY_CUSTOMER: (customerId) => `/accounts/customer/${customerId}`,
    OPEN: "/accounts",
    ACTIVATE: (id) => `/accounts/${id}/activate`,
    DEACTIVATE: (id) => `/accounts/${id}/deactivate`,

  },
  TRANSACTIONS: {
    ALL: "/api/transactions/all",
    BY_ID: (id) => `/api/transactions/${id}`,
    DEPOSIT: "/api/transactions/deposit",
    WITHDRAW: "/api/transactions/withdraw",
    TRANSFER: "/api/transactions/transfer",
  },
};
