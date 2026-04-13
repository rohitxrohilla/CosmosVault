import { useAuth } from '../context/authContext'
import { useNavigate } from 'react-router-dom'
import FileManager from '../components/FileManager'
import NodeDashboard from '../components/NodeDashboard'

export default function Dashboard() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="min-h-screen bg-gray-100">
      {/* Navbar */}
      <nav className="bg-white shadow-sm px-6 py-4 flex
                      items-center justify-between">
        <div>
          <h1 className="text-lg font-bold text-gray-800">
            Distributed File Storage
          </h1>
          <p className="text-xs text-gray-500">
            Welcome, {user?.name}
          </p>
        </div>
        <button
          onClick={handleLogout}
          className="text-sm text-gray-600 hover:text-red-600
                     transition-colors"
        >
          Logout
        </button>
      </nav>

      {/* Main content */}
      <div className="max-w-5xl mx-auto px-4 py-6 grid
                      grid-cols-1 lg:grid-cols-3 gap-6">
        {/* File Manager takes 2/3 width on large screens */}
        <div className="lg:col-span-2">
          <FileManager />
        </div>

        {/* Node Dashboard takes 1/3 width */}
        <div className="lg:col-span-1">
          <NodeDashboard />
        </div>
      </div>
    </div>
  )
}