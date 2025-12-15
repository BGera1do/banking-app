import { useState, useEffect } from "react";
import { cardService, accountService } from "../../../api/banking";
import {
  validateCreditCardRequest,
  validateDebitCardRequest,
} from "../../../utils/validation";
import "../../admin/manage-bankers/ManageBankers.css";
import "../../banker/account-requests/AccountRequests.css";
import "./MyCards.css";

export function MyCardsPage() {
  const [cards, setCards] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [showDebitModal, setShowDebitModal] = useState(false);
  const [showCreditModal, setShowCreditModal] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      const [cardsData, accountsData] = await Promise.all([
        cardService.getMyCards(),
        accountService.getMyAccounts(),
      ]);
      setCards(cardsData);
      setAccounts(
        accountsData.filter(
          (a) => a.accountType === "CURRENT" && a.status === "ACTIVE"
        )
      );
    } catch {
      setError("Failed to load data");
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <div className="loading">Loading cards...</div>;
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>My Cards</h1>
        <div className="button-group">
          <button
            className="btn-primary"
            onClick={() => setShowDebitModal(true)}
            disabled={accounts.length === 0}
          >
            Request Debit Card
          </button>
          <button
            className="btn-primary"
            onClick={() => setShowCreditModal(true)}
          >
            Request Credit Card
          </button>
        </div>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="cards-grid">
        {cards.length === 0 ? (
          <div className="no-cards">
            <p>You don't have any cards yet.</p>
            <p>Request a debit or credit card to get started!</p>
          </div>
        ) : (
          cards.map((card) => (
            <div
              key={card.id}
              className={`card-visual ${card.cardType.toLowerCase()}`}
            >
              <div className="card-header">
                <span className="card-type">{card.cardType} CARD</span>
                <span className={`status-badge ${card.status.toLowerCase()}`}>
                  {card.status}
                </span>
              </div>
              <div className="card-number">{card.cardNumber}</div>
              <div className="card-details">
                <div>
                  <span className="label">VALID THRU</span>
                  <span>
                    {new Date(card.expiryDate).toLocaleDateString("en-US", {
                      month: "2-digit",
                      year: "2-digit",
                    })}
                  </span>
                </div>
                <div>
                  <span className="label">CVV</span>
                  <span>***</span>
                </div>
              </div>
              {card.cardType === "CREDIT" && (
                <div className="card-credit-info">
                  <div>Limit: €{card.creditLimit?.toFixed(2)}</div>
                </div>
              )}
            </div>
          ))
        )}
      </div>

      {showDebitModal && (
        <RequestDebitCardModal
          accounts={accounts}
          onClose={() => setShowDebitModal(false)}
          onSuccess={() => {
            setShowDebitModal(false);
            loadData();
          }}
        />
      )}

      {showCreditModal && (
        <RequestCreditCardModal
          onClose={() => setShowCreditModal(false)}
          onSuccess={() => {
            setShowCreditModal(false);
            loadData();
          }}
        />
      )}
    </div>
  );
}

function RequestDebitCardModal({ accounts, onClose, onSuccess }) {
  const [accountId, setAccountId] = useState(accounts[0]?.id || 0);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError("");
    setSuccess("");
    setFieldErrors({});

    // Validate form
    const validation = validateDebitCardRequest({ accountId });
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
      await cardService.requestDebitCard({ accountId });
      setSuccess("Debit card request submitted successfully!");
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
          <h2>Request Debit Card</h2>
          <button className="close-btn" onClick={onClose}>
            ×
          </button>
        </div>

        {error && <div className="error-alert">{error}</div>}
        {success && <div className="success-alert">{success}</div>}

        <form onSubmit={handleSubmit} className="modal-form" noValidate>
          <div className="form-group">
            <label>Select Account</label>
            <select
              value={accountId}
              onChange={(e) => setAccountId(parseInt(e.target.value))}
            >
              <option value={0}>Select an account</option>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>
                  {account.iban} - €{account.balance.toFixed(2)}
                </option>
              ))}
            </select>
            {fieldErrors.accountId && (
              <span className="field-error">{fieldErrors.accountId}</span>
            )}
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

function RequestCreditCardModal({ onClose, onSuccess }) {
  const [monthlySalary, setMonthlySalary] = useState(1000);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError("");
    setSuccess("");
    setFieldErrors({});

    // Validate form
    const validation = validateCreditCardRequest({ monthlySalary });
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
      await cardService.requestCreditCard({
        monthlySalary: monthlySalary,
      });
      setSuccess(
        "Credit card request submitted successfully! A banker will review your request."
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
          <h2>Request Credit Card</h2>
          <button className="close-btn" onClick={onClose}>
            ×
          </button>
        </div>

        {error && <div className="error-alert">{error}</div>}
        {success && <div className="success-alert">{success}</div>}

        <form onSubmit={handleSubmit} className="modal-form" noValidate>
          <div className="form-group">
            <label>Monthly Salary (€)</label>
            <input
              type="number"
              value={monthlySalary}
              onChange={(e) =>
                setMonthlySalary(parseFloat(e.target.value) || 0)
              }
            />
            {fieldErrors.monthlySalary && (
              <span className="field-error">{fieldErrors.monthlySalary}</span>
            )}
            <small className="form-hint">
              Interest rate is determined by your salary: 8% (salary &gt; €1000)
              or 10% (€500-€1000). Requests with salary below €500 will be
              auto-rejected.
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
