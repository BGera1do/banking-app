import { useState, useEffect } from "react";
import { accountService } from "../../../api/banking";
import { ConfirmModal, InputModal } from "../../../components/modal";
import "../../admin/manage-bankers/ManageBankers.css";
import "./AccountRequests.css";

export function AccountRequestsPage() {
  const [requests, setRequests] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [approveTarget, setApproveTarget] = useState(null);
  const [rejectTarget, setRejectTarget] = useState(null);
  const [isProcessing, setIsProcessing] = useState(false);

  useEffect(() => {
    loadRequests();
  }, []);

  const loadRequests = async () => {
    try {
      setIsLoading(true);
      const data = await accountService.getPendingAccountRequests();
      setRequests(data);
    } catch {
      setError("Failed to load account requests");
    } finally {
      setIsLoading(false);
    }
  };

  const handleApproveConfirm = async () => {
    if (!approveTarget) return;

    setIsProcessing(true);
    try {
      await accountService.reviewAccountRequest(approveTarget.id, {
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

  const handleRejectConfirm = async (reason) => {
    if (!rejectTarget) return;

    setIsProcessing(true);
    try {
      await accountService.reviewAccountRequest(rejectTarget.id, {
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

  if (isLoading) {
    return <div className="loading">Loading requests...</div>;
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>Account Requests</h1>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Client ID</th>
              <th>Account Type</th>
              <th>Status</th>
              <th>Requested At</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {requests.length === 0 ? (
              <tr>
                <td colSpan={6} className="no-data">
                  No pending requests
                </td>
              </tr>
            ) : (
              requests.map((request) => (
                <tr key={request.id}>
                  <td>{request.id}</td>
                  <td>{request.clientId}</td>
                  <td>
                    <span className="type-badge current">CURRENT</span>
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
                          onClick={() => setApproveTarget(request)}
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
        title="Approve Account Request"
        message={`Are you sure you want to approve this account request from Client #${approveTarget?.clientId}?`}
        confirmText="Approve Request"
        variant="success"
        isLoading={isProcessing}
      />

      <InputModal
        isOpen={!!rejectTarget}
        onClose={() => setRejectTarget(null)}
        onSubmit={handleRejectConfirm}
        title="Reject Account Request"
        message={`Please provide a reason for rejecting this account request from Client #${rejectTarget?.clientId}.`}
        inputLabel="Rejection Reason"
        inputType="textarea"
        placeholder="Enter the reason for rejection..."
        submitText="Reject Request"
        isLoading={isProcessing}
      />
    </div>
  );
}
