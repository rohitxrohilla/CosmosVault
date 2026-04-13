import { useState, useEffect, useRef } from 'react'
import { uploadFile, listFiles, downloadFile, deleteFile }
  from '../api/files'

function formatBytes(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric'
  })
}

export default function FileManager() {
  const [files, setFiles] = useState([])
  const [uploading, setUploading] = useState(false)
  const [progress, setProgress] = useState(0)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const fileInputRef = useRef()

  const fetchFiles = async () => {
    try {
      const res = await listFiles()
      setFiles(res.data)
    } catch (err) {
      console.error('Failed to fetch files', err)
    }
  }

  useEffect(() => {
    fetchFiles()
  }, [])

  const handleUpload = async (e) => {
    const file = e.target.files[0]
    if (!file) return

    setError('')
    setSuccess('')
    setUploading(true)
    setProgress(0)

    const formData = new FormData()
    formData.append('file', file)

    try {
      await uploadFile(formData, setProgress)
      setSuccess(`"${file.name}" uploaded successfully!`)
      await fetchFiles()
    } catch (err) {
      setError('Upload failed. Please try again.')
    } finally {
      setUploading(false)
      setProgress(0)
      // Reset file input
      if (fileInputRef.current) fileInputRef.current.value = ''
    }
  }

  const handleDownload = async (fileId, fileName) => {
    try {
      await downloadFile(fileId, fileName)
    } catch (err) {
      setError('Download failed. Please try again.')
    }
  }

  const handleDelete = async (fileId, fileName) => {
    if (!window.confirm(`Delete "${fileName}"?`)) return
    try {
      await deleteFile(fileId)
      setSuccess(`"${fileName}" deleted.`)
      await fetchFiles()
    } catch (err) {
      setError('Delete failed.')
    }
  }

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <h2 className="text-lg font-semibold text-gray-800 mb-4">
        My Files
      </h2>

      {/* Upload area */}
      <div className="border-2 border-dashed border-gray-300
                      rounded-lg p-6 text-center mb-4
                      hover:border-blue-400 transition-colors">
        <input
          ref={fileInputRef}
          type="file"
          onChange={handleUpload}
          className="hidden"
          id="fileInput"
          disabled={uploading}
        />
        <label htmlFor="fileInput"
               className="cursor-pointer">
          <p className="text-gray-500 text-sm">
            {uploading
              ? 'Uploading...'
              : 'Click to select a file or drag and drop'}
          </p>
          <p className="text-xs text-gray-400 mt-1">
            Any file type supported
          </p>
        </label>

        {/* Progress bar */}
        {uploading && (
          <div className="mt-3">
            <div className="w-full bg-gray-200 rounded-full h-2">
              <div
                className="bg-blue-500 h-2 rounded-full
                           transition-all duration-300"
                style={{ width: `${progress}%` }}
              />
            </div>
            <p className="text-xs text-gray-500 mt-1">
              {progress}%
            </p>
          </div>
        )}
      </div>

      {/* Messages */}
      {error && (
        <div className="bg-red-100 text-red-700 p-3 rounded
                        text-sm mb-3">
          {error}
        </div>
      )}
      {success && (
        <div className="bg-green-100 text-green-700 p-3 rounded
                        text-sm mb-3">
          {success}
        </div>
      )}

      {/* File list */}
      {files.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-6">
          No files uploaded yet
        </p>
      ) : (
        <div className="space-y-2">
          {files.map((file) => (
            <div key={file.fileId}
                 className="flex items-center justify-between
                            p-3 border border-gray-200 rounded-lg
                            hover:bg-gray-50">
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-gray-800
                              truncate">
                  {file.fileName}
                </p>
                <p className="text-xs text-gray-400">
                  {formatBytes(file.fileSize)} ·{' '}
                  {file.totalChunks} chunk
                  {file.totalChunks !== 1 ? 's' : ''} ·{' '}
                  {formatDate(file.createdAt)}
                </p>
              </div>

              <div className="flex gap-2 ml-4">
                <button
                  onClick={() =>
                    handleDownload(file.fileId, file.fileName)}
                  className="text-xs bg-blue-50 text-blue-600
                             hover:bg-blue-100 px-3 py-1 rounded
                             transition-colors"
                >
                  Download
                </button>
                <button
                  onClick={() =>
                    handleDelete(file.fileId, file.fileName)}
                  className="text-xs bg-red-50 text-red-600
                             hover:bg-red-100 px-3 py-1 rounded
                             transition-colors"
                >
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}