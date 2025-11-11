import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { useDropzone } from 'react-dropzone'
import { imageApi, ImageMetadata } from '../lib/api'
import { Upload, Edit, Trash2, Image as ImageIcon } from 'lucide-react'

export default function Dashboard() {
  const [images, setImages] = useState<ImageMetadata[]>([])
  const [loading, setLoading] = useState(true)
  const [uploading, setUploading] = useState(false)
  const navigate = useNavigate()

  const loadImages = async () => {
    try {
      const response = await imageApi.getAll()
      setImages(response.data.content)
    } catch (error) {
      console.error('Failed to load images:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadImages()
  }, [])

  const onDrop = useCallback(async (acceptedFiles: File[]) => {
    if (acceptedFiles.length === 0) return

    setUploading(true)
    try {
      for (const file of acceptedFiles) {
        await imageApi.upload(file)
      }
      await loadImages()
    } catch (error) {
      console.error('Upload failed:', error)
      alert('Failed to upload image. Please try again.')
    } finally {
      setUploading(false)
    }
  }, [])

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: {
      'image/*': ['.png', '.jpg', '.jpeg', '.webp', '.gif']
    },
    maxSize: 50 * 1024 * 1024, // 50MB
  })

  const handleDelete = async (id: string) => {
    if (!confirm('Are you sure you want to delete this image?')) return

    try {
      await imageApi.delete(id)
      setImages(images.filter(img => img.id !== id))
    } catch (error) {
      console.error('Delete failed:', error)
      alert('Failed to delete image. Please try again.')
    }
  }

  const handleEdit = (id: string) => {
    navigate(`/editor/${id}`)
  }

  return (
    <div className="min-h-screen bg-slate-900 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-white mb-2">My Images</h1>
          <p className="text-gray-400">Upload and edit your photos</p>
        </div>

        {/* Upload Area */}
        <div
          {...getRootProps()}
          className={`card mb-8 cursor-pointer border-2 border-dashed transition-all ${
            isDragActive
              ? 'border-blue-500 bg-blue-500/10'
              : 'border-gray-600 hover:border-gray-500'
          }`}
        >
          <input {...getInputProps()} />
          <div className="text-center py-12">
            <Upload className="w-12 h-12 mx-auto mb-4 text-gray-400" />
            {uploading ? (
              <p className="text-lg text-gray-300">Uploading...</p>
            ) : isDragActive ? (
              <p className="text-lg text-blue-400">Drop the files here...</p>
            ) : (
              <>
                <p className="text-lg text-gray-300 mb-2">
                  Drag & drop images here, or click to select
                </p>
                <p className="text-sm text-gray-500">
                  Supports: PNG, JPG, WEBP, GIF (Max 50MB)
                </p>
              </>
            )}
          </div>
        </div>

        {/* Images Grid */}
        {loading ? (
          <div className="text-center py-12">
            <div className="inline-block animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
            <p className="mt-4 text-gray-400">Loading images...</p>
          </div>
        ) : images.length === 0 ? (
          <div className="card text-center py-12">
            <ImageIcon className="w-16 h-16 mx-auto mb-4 text-gray-600" />
            <p className="text-lg text-gray-400">No images yet</p>
            <p className="text-sm text-gray-500 mt-2">Upload your first image to get started</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
            {images.map((image) => (
              <div key={image.id} className="card p-4 group">
                <div className="aspect-square bg-gray-900 rounded-lg overflow-hidden mb-4">
                  <img
                    src={image.thumbnailUrl}
                    alt={image.originalFilename}
                    className="w-full h-full object-cover"
                  />
                </div>
                <div className="mb-3">
                  <p className="text-sm text-gray-300 truncate mb-1">
                    {image.originalFilename}
                  </p>
                  <p className="text-xs text-gray-500">
                    {image.width} × {image.height} • {(image.size / 1024 / 1024).toFixed(2)} MB
                  </p>
                </div>
                <div className="flex space-x-2">
                  <button
                    onClick={() => handleEdit(image.id)}
                    className="flex-1 flex items-center justify-center space-x-2 px-3 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition-colors"
                  >
                    <Edit className="w-4 h-4" />
                    <span>Edit</span>
                  </button>
                  <button
                    onClick={() => handleDelete(image.id)}
                    className="px-3 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg transition-colors"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}

