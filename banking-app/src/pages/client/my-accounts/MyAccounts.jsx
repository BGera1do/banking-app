import { useState, useEffect } from "react";
import { accountService } from "../../../api/banking";
import "../../admin/manage-bankers/ManageBankers.css";
import "../../banker/account-requests/AccountRequests.css";
import "../../banker/all-accounts/AllAccounts.css";

export function MyAccountsPage() {
  const [accounts, setAccounts] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [showRequestModal, setShowRequestModal] = useState(false);

  useEffect(() => {
    loadAccounts();
  }, []);

  const loadAccounts = async () => {
    try {
      setIsLoading(true);
      const data = await accountService.getMyAccounts();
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
        <h1>My Accounts</h1>
        <button
          className="btn-primary"
          onClick={() => setShowRequestModal(true)}
        >
          Request New Account
        </button>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="accounts-grid">
        {accounts.length === 0 ? (
          <div className="no-accounts">
            <p>You don't have any accounts yet.</p>
            <p>Request a new account to get started!</p>
          </div>
        ) : (
          accounts.map((account) => (
            <div key={account.id} className="account-card">
              <div className="account-header">
                <span
                  className={`type-badge ${account.accountType.toLowerCase()}`}
                >
                  {account.accountType}
                </span>
                <span
                  className={`status-badge ${account.status.toLowerCase()}`}
                >
                  {account.status}
                </span>
              </div>
              <div className="account-iban">{account.iban}</div>
              <div
                className={`account-balance ${
                  account.balance < 0 ? "negative" : "positive"
                }`}
              >
                €{account.balance.toFixed(2)}
              </div>
              <div className="account-date">
                Opened: {new Date(account.createdAt).toLocaleDateString()}
              </div>
            </div>
          ))
        )}
      </div>

      {showRequestModal && (
        <RequestAccountModal
          onClose={() => setShowRequestModal(false)}
          onSuccess={() => {
            setShowRequestModal(false);
            loadAccounts();
          }}
        />
      )}
    </div>
  );
}

function RequestAccountModal({ onClose, onSuccess }) {
  const [accountType, setAccountType] = useState("CURRENT");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError("");
    setSuccess("");

    try {
      await accountService.requestAccount();
      setSuccess(
        "Account request submitted successfully! A banker will review your request."
      );
      setTimeout(() => {
        onSuccess();
      }, 2000);
    } catch (err) {
      if (err && typeof err === "object" && "response" in err) {
        const error = err.response?.data?.message || "Failed to submit request";
        setError(error);
      } else {
        setError("Failed to submit request");
      }
      setIsSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal">
        <div className="modal-header">
          <h2>Request New Account</h2>
          <button className="close-btn" onClick={onClose}>
            ×
          </button>
        </div>

        {error && <div className="error-alert">{error}</div>}
        {success && <div className="success-alert">{success}</div>}

        <form onSubmit={handleSubmit} className="modal-form" noValidate>
          <div className="form-group">
            <label>Account Type</label>
            <select
              value={accountType}
              onChange={(e) => setAccountType(e.target.value)}
            >
              <option value="CURRENT">Current Account</option>
            </select>
            <small className="form-hint">
              Technical accounts are created automatically when you request a
              credit card.
            </small>
          </div>

          <div className="modal-actions">
            <button type="button" className="btn-secondary" onClick={onClose}>
              Cancel
            </button>
            <button
              type="submit"
              className="btn-primary"
              disabled={isSubmitting}
            >
              {isSubmitting ? "Submitting..." : "Submit Request"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
