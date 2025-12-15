import { useState, useEffect } from "react";
import { cardService } from "../../../api/banking";
import { ConfirmModal, InputModal } from "../../../components/modal";
import { validatePositive } from "../../../utils/validation";
import "../../admin/manage-bankers/ManageBankers.css";
import "../account-requests/AccountRequests.css";

export function CardRequestsPage() {
  const [requests, setRequests] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [approveTarget, setApproveTarget] = useState(null);
  const [rejectTarget, setRejectTarget] = useState(null);
  const [creditLimitTarget, setCreditLimitTarget] = useState(null);
  const [isProcessing, setIsProcessing] = useState(false);
  const [creditLimitError, setCreditLimitError] = useState("");

  useEffect(() => {
    loadRequests();
  }, []);

  const loadRequests = async () => {
    try {
      setIsLoading(true);
      const data = await cardService.getPendingCardRequests();
      setRequests(data);
    } catch {
      setError("Failed to load card requests");
    } finally {
      setIsLoading(false);
    }
  };

  const handleApproveConfirm = async () => {
    if (!approveTarget) return;

    setIsProcessing(true);
    try {
      await cardService.reviewCardRequest(approveTarget.id, {
        approved: true,
      });
      setApproveTarget(null);
      loadRequests();
    } catch {
      setError("Failed to approve request");
    } finally {
      setIsProcessing(false);
    }
  };

  const handleCreditApprove = async (limit) => {
    if (!creditLimitTarget) return;

    setCreditLimitError("");
    const creditLimit = parseFloat(limit);

    if (isNaN(creditLimit)) {
      setCreditLimitError("Credit limit is required");
      return;
    }

    const validationError = validatePositive(creditLimit, "Credit limit");
    if (validationError) {
      setCreditLimitError(validationError);
      return;
    }

    setIsProcessing(true);
    try {
      await cardService.reviewCardRequest(creditLimitTarget.id, {
        approved: true,
        creditLimit: creditLimit,
      });
      setCreditLimitTarget(null);
      setCreditLimitError("");
      loadRequests();
    } catch {
      setError("Failed to approve request");
    } finally {
      setIsProcessing(false);
    }
  };

  const handleRejectConfirm = async (reason) => {
    if (!rejectTarget) return;

    setIsProcessing(true);
    try {
      await cardService.reviewCardRequest(rejectTarget.id, {
        approved: false,
        rejectionReason: reason,
      });
      setRejectTarget(null);
      loadRequests();
    } catch {
      setError("Failed to reject request");
    } finally {
      setIsProcessing(false);
    }
  };

  const handleApproveClick = (request) => {
    if (request.cardType === "CREDIT") {
      setCreditLimitTarget(request);
    } else {
      setApproveTarget(request);
    }
  };

  if (isLoading) {
    return <div className="loading">Loading requests...</div>;
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>Card Requests</h1>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Client ID</th>
              <th>Card Type</th>
              <th>Account ID</th>
              <th>Monthly Salary</th>
              <th>Status</th>
              <th>Requested At</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {requests.length === 0 ? (
              <tr>
                <td colSpan={8} className="no-data">
                  No pending requests
                </td>
              </tr>
            ) : (
              requests.map((request) => (
                <tr key={request.id}>
                  <td>{request.id}</td>
                  <td>{request.clientId}</td>
                  <td>
                    <span
                      className={`type-badge ${request.cardType.toLowerCase()}`}
                    >
                      {request.cardType}
                    </span>
                  </td>
                  <td>{request.selectedAccountId || "N/A"}</td>
                  <td>
                    {request.monthlySalary
                      ? `€${request.monthlySalary.toFixed(2)}`
                      : "N/A"}
                  </td>
                  <td>
                    <span
                      className={`status-badge ${request.status.toLowerCase()}`}
                    >
                      {request.status}
                    </span>
                  </td>
                  <td>{new Date(request.createdAt).toLocaleDateString()}</td>
                  <td>
                    {request.status === "PENDING" && (
                      <div className="action-buttons">
                        <button
                          className="btn-approve"
                          onClick={() => handleApproveClick(request)}
                        >
                          Approve
                        </button>
                        <button
                          className="btn-reject"
                          onClick={() => setRejectTarget(request)}
                        >
                          Reject
                        </button>
                      </div>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <ConfirmModal
        isOpen={!!approveTarget}
        onClose={() => setApproveTarget(null)}
        onConfirm={handleApproveConfirm}
        title="Approve Debit Card Request"
        message={`Are you sure you want to approve this debit card request from Client #${approveTarget?.clientId}?`}
        confirmText="Approve Request"
        variant="success"
        isLoading={isProcessing}
      />

      {creditLimitTarget && (
        <div className="modal-overlay">
          <div className="modal">
            <div className="modal-header">
              <h2>Approve Credit Card Request</h2>
              <button
                className="close-btn"
                onClick={() => {
                  setCreditLimitTarget(null);
                  setCreditLimitError("");
                }}
              >
                ×
              </button>
            </div>

            {creditLimitError && (
              <div className="error-alert">{creditLimitError}</div>
            )}

            <form
              onSubmit={(e) => {
                e.preventDefault();
                const formData = new FormData(e.currentTarget);
                const limit = formData.get("creditLimit");
                handleCreditApprove(limit);
              }}
              className="modal-form"
              noValidate
            >
              <p className="input-modal-message">
                Enter the approved credit limit for Client #
                {creditLimitTarget.clientId}. Monthly salary: €
                {creditLimitTarget.monthlySalary?.toFixed(2) || "N/A"}
              </p>
              <div className="form-group">
                <label>Credit Limit (€)</label>
                <input
                  type="number"
                  name="creditLimit"
                  defaultValue="1000"
                  placeholder="Enter credit limit..."
                />
              </div>
              <div className="modal-actions">
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => {
                    setCreditLimitTarget(null);
                    setCreditLimitError("");
                  }}
                  disabled={isProcessing}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn-primary"
                  disabled={isProcessing}
                >
                  {isProcessing ? "Processing..." : "Approve with Limit"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <InputModal
        isOpen={!!rejectTarget}
        onClose={() => setRejectTarget(null)}
        onSubmit={handleRejectConfirm}
        title="Reject Card Request"
        message={`Please provide a reason for rejecting this ${rejectTarget?.cardType.toLowerCase()} card request from Client #${
          rejectTarget?.clientId
        }.`}
        inputLabel="Rejection Reason"
        inputType="textarea"
        placeholder="Enter the reason for rejection..."
        submitText="Reject Request"
        isLoading={isProcessing}
      />
    </div>
  );
}
