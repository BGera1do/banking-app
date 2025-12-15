import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AuthProvider } from "./context/AuthContext";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { Layout } from "./components/Layout";
import { LoginPage } from "./pages/login/Login";
import { Dashboard } from "./pages/dashboard/Dashboard";
import { UnauthorizedPage } from "./pages/unauthorized/Unauthorized";
import { ManageBankersPage } from "./pages/admin/manage-bankers/ManageBankers";
import { ManageClientsPage } from "./pages/banker/manage-clients/ManageClients";
import { AccountRequestsPage } from "./pages/banker/account-requests/AccountRequests";
import { CardRequestsPage } from "./pages/banker/card-requests/CardRequests";
import { AllAccountsPage } from "./pages/banker/all-accounts/AllAccounts";
import { AllTransactionsPage } from "./pages/banker/all-transactions/AllTransactions";
import { MyAccountsPage } from "./pages/client/my-accounts/MyAccounts";
import { MyCardsPage } from "./pages/client/my-cards/MyCards";
import { MyTransactionsPage } from "./pages/client/my-transactions/MyTransactions";
import { TransferPage } from "./pages/client/transfer/Transfer";
import "./App.css";

const queryClient = new QueryClient();

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/unauthorized" element={<UnauthorizedPage />} />

            {/* Protected Routes */}
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <Layout>
                    <Dashboard />
                  </Layout>
                </ProtectedRoute>
              }
            />

            {/* Admin Routes */}
            <Route
              path="/admin/bankers"
              element={
                <ProtectedRoute allowedRoles={["ADMIN"]}>
                  <Layout>
                    <ManageBankersPage />
                  </Layout>
                </ProtectedRoute>
              }
            />

            {/* Banker Routes */}
            <Route
              path="/banker/clients"
              element={
                <ProtectedRoute allowedRoles={["BANKER"]}>
                  <Layout>
                    <ManageClientsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/banker/accounts"
              element={
                <ProtectedRoute allowedRoles={["BANKER"]}>
                  <Layout>
                    <AllAccountsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/banker/account-requests"
              element={
                <ProtectedRoute allowedRoles={["BANKER"]}>
                  <Layout>
                    <AccountRequestsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/banker/card-requests"
              element={
                <ProtectedRoute allowedRoles={["BANKER"]}>
                  <Layout>
                    <CardRequestsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/banker/transactions"
              element={
                <ProtectedRoute allowedRoles={["BANKER"]}>
                  <Layout>
                    <AllTransactionsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />

            {/* Client Routes */}
            <Route
              path="/accounts"
              element={
                <ProtectedRoute allowedRoles={["CLIENT"]}>
                  <Layout>
                    <MyAccountsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/cards"
              element={
                <ProtectedRoute allowedRoles={["CLIENT"]}>
                  <Layout>
                    <MyCardsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/transactions"
              element={
                <ProtectedRoute allowedRoles={["CLIENT"]}>
                  <Layout>
                    <MyTransactionsPage />
                  </Layout>
                </ProtectedRoute>
              }
            />
            <Route
              path="/transfer"
              element={
                <ProtectedRoute allowedRoles={["CLIENT"]}>
                  <Layout>
                    <TransferPage />
                  </Layout>
                </ProtectedRoute>
              }
            />

            {/* Catch all */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  );
}

export default App;
