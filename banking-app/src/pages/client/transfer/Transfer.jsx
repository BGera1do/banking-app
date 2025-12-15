import { useState, useEffect } from "react";
import { transactionService, accountService } from "../../../api/banking";
import { validateTransferRequest } from "../../../utils/validation";
import "../../admin/manage-bankers/ManageBankers.css";
import "./Transfer.css";

export function TransferPage() {
  const [accounts, setAccounts] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});

  const [formData, setFormData] = useState({
    sourceAccountId: 0,
    destinationIban: "",
    amount: 0,
    description: "",
  });

  useEffect(() => {
    loadAccounts();
  }, []);

  const loadAccounts = async () => {
    try {
      setIsLoading(true);
      const data = await accountService.getMyAccounts();
      const activeAccounts = data.filter((a) => a.status === "ACTIVE");
      setAccounts(activeAccounts);
      if (activeAccounts.length > 0) {
        setFormData((prev) => ({
          ...prev,
          sourceAccountId: activeAccounts[0].id,
        }));
      }
    } catch {
      setError("Failed to load accounts");
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError("");
    setSuccess("");
    setFieldErrors({});

    // Validate form
    const validation = validateTransferRequest({
      sourceAccountId: formData.sourceAccountId,
      destinationIban: formData.destinationIban,
      amount: formData.amount,
      description: formData.description,
    });
    if (!validation.isValid) {
      const errors = {};
      validation.errors.forEach((err) => {
        errors[err.field] = err.message;
      });
      setFieldErrors(errors);
      setIsSubmitting(false);
      return;
    }

    try {
      await transactionService.transfer(formData);
      setSuccess("Transfer completed successfully!");
      setFormData((prev) => ({
        ...prev,
        destinationIban: "",
        amount: 0,
        description: "",
      }));
      loadAccounts(); // Refresh balances
    } catch (err) {
      if (err && typeof err === "object" && "response" in err) {
        setError(err.response?.data?.message || "Failed to complete transfer");
      } else {
        setError("Failed to complete transfer");
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const selectedAccount = accounts.find(
    (a) => a.id === formData.sourceAccountId
  );

  if (isLoading) {
    return <div className="loading">Loading...</div>;
  }

  if (accounts.length === 0) {
    return (
      <div className="manage-bankers">
        <div className="page-header">
          <h1>New Transfer</h1>
        </div>
        <div className="no-accounts-message">
          <p>You need an active account to make transfers.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>New Transfer</h1>
      </div>

      <div className="transfer-container">
        <div className="transfer-form-card">
          {error && <div className="error-alert">{error}</div>}
          {success && <div className="success-alert">{success}</div>}

          <form onSubmit={handleSubmit} className="transfer-form" noValidate>
            <div className="form-group">
              <label>From Account</label>
              <select
                value={formData.sourceAccountId}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    sourceAccountId: parseInt(e.target.value),
                  })
                }
              >
                {accounts.map((account) => (
                  <option key={account.id} value={account.id}>
                    {account.iban} ({account.accountType}) - €
                    {account.balance.toFixed(2)}
                  </option>
                ))}
              </select>
            </div>

            {selectedAccount && (
              <div className="account-info">
                <div className="info-label">Current Balance</div>
                <div className="info-value">
                  €{selectedAccount.balance.toFixed(2)}
                </div>
                {selectedAccount.accountType === "TECHNICAL" && (
                  <small className="info-hint">
                    Credit card transactions will include interest charges
                  </small>
                )}
              </div>
            )}

            <div className="form-group">
              <label>To IBAN</label>
              <input
                type="text"
                value={formData.destinationIban}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    destinationIban: e.target.value.toUpperCase(),
                  })
                }
                placeholder="e.g., AL35202111090000000001234567"
              />
              {fieldErrors.destinationIban && (
                <span className="field-error">
                  {fieldErrors.destinationIban}
                </span>
              )}
            </div>

            <div className="form-group">
              <label>Amount (€)</label>
              <input
                type="number"
                value={formData.amount || ""}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    amount: parseFloat(e.target.value) || 0,
                  })
                }
                placeholder="0.00"
              />
              {fieldErrors.amount && (
                <span className="field-error">{fieldErrors.amount}</span>
              )}
            </div>

            <div className="form-group">
              <label>Description</label>
              <input
                type="text"
                value={formData.description}
                onChange={(e) =>
                  setFormData({ ...formData, description: e.target.value })
                }
                placeholder="Payment for..."
              />
            </div>

            <button
              type="submit"
              className="btn-primary transfer-btn"
              disabled={isSubmitting}
            >
              {isSubmitting ? "Processing..." : "Send Transfer"}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
