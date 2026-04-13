import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/authContext'
import Login from './pages/login'
import Register from './pages/Register'
import Dashboard from './pages/DashBoard'

// Protect dashboard — redirect to login if not authenticated
function PrivateRoute({ children }) {
  const { user } = useAuth()
  return user ? children : <Navigate to="/login" />
}

function AppRoutes() {
  const { user } = useAuth()
  return (
    <Routes>
      <Route path="/login"
             element={user
               ? <Navigate to="/dashboard" />
               : <Login />}
      />
      <Route path="/register"
             element={user
               ? <Navigate to="/dashboard" />
               : <Register />}
      />
      <Route path="/dashboard"
             element={
               <PrivateRoute>
                 <Dashboard />
               </PrivateRoute>
             }
      />
      <Route path="*" element={<Navigate to="/login" />} />
    </Routes>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  )
}