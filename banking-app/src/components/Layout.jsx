import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import "./Layout.css";

export function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  const getNavLinks = () => {
    if (!user) return null;

    switch (user.role) {
      case "ADMIN":
        return (
          <>
            <Link to="/admin/bankers">Manage Bankers</Link>
          </>
        );
      case "BANKER":
        return (
          <>
            <Link to="/banker/clients">Manage Clients</Link>
            <Link to="/banker/accounts">All Accounts</Link>
            <Link to="/banker/account-requests">Account Requests</Link>
            <Link to="/banker/card-requests">Card Requests</Link>
            <Link to="/banker/transactions">All Transactions</Link>
          </>
        );
      case "CLIENT":
        return (
          <>
            <Link to="/accounts">My Accounts</Link>
            <Link to="/cards">My Cards</Link>
            <Link to="/transactions">My Transactions</Link>
            <Link to="/transfer">New Transfer</Link>
          </>
        );
      default:
        return null;
    }
  };

  return (
    <div className="layout">
      <header className="header">
        <div className="header-content">
          <Link to="/" className="logo">
            🏦 Banking App
          </Link>
          <nav className="nav">{getNavLinks()}</nav>
          <div className="user-info">
            {user && (
              <>
                <span className="username">{user.username}</span>
                <span className="role-badge">{user.role}</span>
                <button onClick={handleLogout} className="logout-btn">
                  Logout
                </button>
              </>
            )}
          </div>
        </div>
      </header>
      <main className="main-content">{children}</main>
    </div>
  );
}
