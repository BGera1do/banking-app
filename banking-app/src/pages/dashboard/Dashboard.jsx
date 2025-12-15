import { useAuth } from "../../context/AuthContext";
import { Navigate } from "react-router-dom";

export function Dashboard() {
  const { user } = useAuth();

  if (!user) return null;

  // Redirect based on role
  switch (user.role) {
    case "ADMIN":
      return <Navigate to="/admin/bankers" replace />;
    case "BANKER":
      return <Navigate to="/banker/clients" replace />;
    case "CLIENT":
      return <Navigate to="/accounts" replace />;
    default:
      return <Navigate to="/login" replace />;
  }
}
