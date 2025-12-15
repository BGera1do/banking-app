import { useState, useEffect } from "react";
import { transactionService } from "../../../api/banking";
import "../../admin/manage-bankers/ManageBankers.css";
import "../../banker/all-transactions/AllTransactions.css";

export function MyTransactionsPage() {
  const [transactions, setTransactions] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    loadTransactions();
  }, []);

  const loadTransactions = async () => {
    try {
      setIsLoading(true);
      const data = await transactionService.getMyTransactions();
      setTransactions(data);
    } catch {
      setError("Failed to load transactions");
    } finally {
      setIsLoading(false);
    }
  };

  // Helper to display the correct account info based on transaction type
  const getDisplayInfo = (transaction) => {
    if (transaction.transactionType === "CREDIT") {
      // Money coming IN - sourceIban is where it came from, destinationIban is my account
      return {
        myAccount: transaction.destinationIban || transaction.sourceIban,
        counterparty: transaction.sourceIban,
        counterpartyLabel: "From",
      };
    } else {
      // Money going OUT - sourceIban is my account, destinationIban is where it went
      return {
        myAccount: transaction.sourceIban,
        counterparty: transaction.destinationIban || "N/A",
        counterpartyLabel: "To",
      };
    }
  };

  if (isLoading) {
    return <div className="loading">Loading transactions...</div>;
  }

  return (
    <div className="manage-bankers">
      <div className="page-header">
        <h1>My Transactions</h1>
      </div>

      {error && <div className="error-alert">{error}</div>}

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Type</th>
              <th>Amount</th>
              <th>My Account</th>
              <th>From/To</th>
              <th>Description</th>
            </tr>
          </thead>
          <tbody>
            {transactions.length === 0 ? (
              <tr>
                <td colSpan={6} className="no-data">
                  No transactions yet
                </td>
              </tr>
            ) : (
              transactions.map((transaction) => {
                const displayInfo = getDisplayInfo(transaction);
                return (
                  <tr key={transaction.id}>
                    <td>{new Date(transaction.createdAt).toLocaleString()}</td>
                    <td>
                      <span
                        className={`transaction-type ${transaction.transactionType.toLowerCase()}`}
                      >
                        {transaction.transactionType}
                      </span>
                    </td>
                    <td
                      className={
                        transaction.transactionType === "CREDIT"
                          ? "positive"
                          : "negative"
                      }
                    >
                      {transaction.transactionType === "CREDIT" ? "+" : "-"}€
                      {transaction.amount.toFixed(2)}
                    </td>
                    <td className="iban">{displayInfo.myAccount}</td>
                    <td className="iban">
                      <span className="counterparty-label">
                        {displayInfo.counterpartyLabel}:{" "}
                      </span>
                      {displayInfo.counterparty}
                    </td>
                    <td>{transaction.description}</td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
