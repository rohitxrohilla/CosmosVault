import { useState, useEffect } from 'react'
import { getNodeHealth, triggerHealthCheck } from '../api/nodes'

export default function NodeDashboard() {
  const [nodes, setNodes] = useState([])
  const [loading, setLoading] = useState(false)
  const [checking, setChecking] = useState(false)

  const fetchHealth = async () => {
    setLoading(true)
    try {
      const res = await getNodeHealth()
      setNodes(res.data)
    } catch (err) {
      console.error('Failed to fetch node health', err)
    } finally {
      setLoading(false)
    }
  }

  const handleCheck = async () => {
    setChecking(true)
    try {
      await triggerHealthCheck()
      await fetchHealth()
    } finally {
      setChecking(false)
    }
  }

  useEffect(() => {
    fetchHealth()
    // Auto-refresh every 30 seconds
    const interval = setInterval(fetchHealth, 30000)
    return () => clearInterval(interval)
  }, [])

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-semibold text-gray-800">
          Storage Nodes
        </h2>
        <button
          onClick={handleCheck}
          disabled={checking}
          className="text-sm bg-gray-100 hover:bg-gray-200
                     px-3 py-1 rounded transition-colors
                     disabled:opacity-50"
        >
          {checking ? 'Checking...' : 'Check Now'}
        </button>
      </div>

      {loading && nodes.length === 0 ? (
        <p className="text-gray-500 text-sm">Loading...</p>
      ) : (
        <div className="space-y-3">
          {nodes.map((node) => (
            <div key={node.nodeId}
                 className="flex items-center justify-between
                            p-3 bg-gray-50 rounded-lg">
              <div className="flex items-center gap-3">
                {/* Green/Red indicator dot */}
                <div className={`w-3 h-3 rounded-full ${
                  node.status === 'HEALTHY'
                    ? 'bg-green-500'
                    : 'bg-red-500'
                }`} />
                <div>
                  <p className="text-sm font-medium text-gray-700">
                    Node {node.nodeId + 1}
                  </p>
                  <p className="text-xs text-gray-400">
                    Port {9001 + node.nodeId}
                  </p>
                </div>
              </div>
              <span className={`text-xs font-semibold px-2 py-1
                               rounded-full ${
                node.status === 'HEALTHY'
                  ? 'bg-green-100 text-green-700'
                  : 'bg-red-100 text-red-700'
              }`}>
                {node.status}
              </span>
            </div>
          ))}
        </div>
      )}

      <p className="text-xs text-gray-400 mt-3">
        Auto-refreshes every 30 seconds
      </p>
    </div>
  )
}