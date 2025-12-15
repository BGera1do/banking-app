import { useState, useEffect } from "react";
import { accountService } from "../../../api/banking";
import "../../admin/manage-bankers/ManageBankers.css";
import "../account-requests/AccountRequests.css";

export function AllAccountsPage() {
  const [accounts, setAccounts] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    loadAccounts();
  }, []);

  const loadAccounts = async () => {
    try {
      setIsLoading(true);
      const data = await accountService.getAllAccounts();
      setAccounts(data);
    } catch {
      setError("Failed to load accounts");
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <div className="loading">Loading accounts...</div>;
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>All Accounts</h1>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Owner ID</th>
              <th>IBAN</th>
              <th>Type</th>
              <th>Balance</th>
              <th>Interest Rate</th>
              <th>Status</th>
              <th>Created At</th>
            </tr>
          </thead>
          <tbody>
            {accounts.length === 0 ? (
              <tr>
                <td colSpan={8} className="no-data">
                  No accounts found
                </td>
              </tr>
            ) : (
              accounts.map((account) => (
                <tr key={account.id}>
                  <td>{account.id}</td>
                  <td>{account.ownerId}</td>
                  <td className="iban">{account.iban}</td>
                  <td>
                    <span
                      className={`type-badge ${account.accountType.toLowerCase()}`}
                    >
                      {account.accountType}
                    </span>
                  </td>
                  <td className={account.balance < 0 ? "negative" : "positive"}>
                    €{account.balance.toFixed(2)}
                  </td>
                  <td>{account.interestRate}%</td>
                  <td>
                    <span
                      className={`status-badge ${account.status.toLowerCase()}`}
                    >
                      {account.status}
                    </span>
                  </td>
                  <td>{new Date(account.createdAt).toLocaleDateString()}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
