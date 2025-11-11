import { useEffect, useRef, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { fabric } from 'fabric'
import { imageApi } from '../lib/api'
import { useEditorStore } from '../store/editorStore'
import {
  Undo,
  Redo,
  Download,
  RotateCw,
  FlipHorizontal,
  FlipVertical,
  Sun,
  ArrowLeft,
} from 'lucide-react'

export default function Editor() {
  const { imageId } = useParams()
  const navigate = useNavigate()
  const canvasRef = useRef<HTMLCanvasElement>(null)
  const {
    canvas,
    setCanvas,
    setCurrentImage,
    saveState,
    undo,
    redo,
    canUndo,
    canRedo,
    addTransform,
    transformPipeline,
    reset,
  } = useEditorStore()

  const [loading, setLoading] = useState(true)
  const [processing, setProcessing] = useState(false)
  const [brightness, setBrightness] = useState(1.0)
  const [selectedFilter, setSelectedFilter] = useState<string>('')

  useEffect(() => {
    if (!imageId) {
      navigate('/dashboard')
      return
    }

    loadImage()

    return () => {
      if (canvas) {
        canvas.dispose()
      }
      reset()
    }
  }, [imageId])

  const loadImage = async () => {
    try {
      const response = await imageApi.getById(imageId!)
      const imageData = response.data

      console.log('Image data:', imageData)
      console.log('Download URL:', imageData.downloadUrl)

      if (!canvasRef.current) return

      const fabricCanvas = new fabric.Canvas(canvasRef.current, {
        width: 800,
        height: 600,
        backgroundColor: '#1e293b',
      })

      fabric.Image.fromURL(imageData.downloadUrl, (img: any) => {
        if (!img) {
          console.error('Failed to load image from URL')
          alert('Failed to load image. Please check if MinIO is accessible.')
          setLoading(false)
          return
        }

        // Scale image to fit canvas
        const scale = Math.min(
          800 / (img.width || 1),
          600 / (img.height || 1)
        )
        img.scale(scale)
        img.set({
          left: 400,
          top: 300,
          originX: 'center',
          originY: 'center',
        })

        fabricCanvas.add(img)
        fabricCanvas.setActiveObject(img)
        fabricCanvas.renderAll()

        setCanvas(fabricCanvas)
        setCurrentImage(imageData.downloadUrl, imageData.id)
        saveState()
        setLoading(false)
      }, { crossOrigin: 'anonymous' })

    } catch (error) {
      console.error('Failed to load image:', error)
      alert('Failed to load image. Check console for details.')
      setLoading(false)
      navigate('/dashboard')
    }
  }

  const handleRotate = () => {
    if (!canvas) return
    const activeObject = canvas.getActiveObject()
    if (!activeObject) return

    activeObject.rotate((activeObject.angle || 0) + 90)
    canvas.renderAll()
    saveState()
    addTransform({ op: 'rotate', angle: 90 })
  }

  const handleFlipHorizontal = () => {
    if (!canvas) return
    const activeObject = canvas.getActiveObject()
    if (!activeObject) return

    activeObject.set('flipX', !activeObject.flipX)
    canvas.renderAll()
    saveState()
    addTransform({ op: 'flip', horizontal: true })
  }

  const handleFlipVertical = () => {
    if (!canvas) return
    const activeObject = canvas.getActiveObject()
    if (!activeObject) return

    activeObject.set('flipY', !activeObject.flipY)
    canvas.renderAll()
    saveState()
    addTransform({ op: 'flip', vertical: true })
  }

  const handleBrightnessChange = (value: number) => {
    setBrightness(value)
    if (!canvas) return
    const activeObject = canvas.getActiveObject()
    if (!activeObject || !(activeObject instanceof fabric.Image)) return

    const filter = new fabric.Image.filters.Brightness({ brightness: value - 1 })
    activeObject.filters = [filter]
    activeObject.applyFilters()
    canvas.renderAll()
  }

  const applyBrightness = () => {
    saveState()
    addTransform({ op: 'adjust', brightness })
  }

  const applyFilter = (filterName: string) => {
    if (!canvas) return
    const activeObject = canvas.getActiveObject()
    if (!activeObject || !(activeObject instanceof fabric.Image)) return

    setSelectedFilter(filterName)

    let filter: any
    switch (filterName) {
      case 'grayscale':
        filter = new fabric.Image.filters.Grayscale()
        break
      case 'sepia':
        filter = new fabric.Image.filters.Sepia()
        break
      case 'invert':
        filter = new fabric.Image.filters.Invert()
        break
      default:
        activeObject.filters = []
        activeObject.applyFilters()
        canvas.renderAll()
        return
    }

    activeObject.filters = [filter]
    activeObject.applyFilters()
    canvas.renderAll()
    saveState()
    addTransform({ op: 'filter', name: filterName })
  }

  const handleSave = async () => {
    if (!canvas || !imageId) return

    setProcessing(true)
    try {
      // Apply transform pipeline to server
      if (transformPipeline.length > 0) {
        await imageApi.transform(imageId, {
          pipeline: transformPipeline,
          outputFormat: 'png',
          quality: 90,
        })
        alert('Image saved successfully!')
      }

      // Also download the canvas version
      const dataURL = canvas.toDataURL({
        format: 'png',
        quality: 1,
      })
      const link = document.createElement('a')
      link.download = 'edited-image.png'
      link.href = dataURL
      link.click()
    } catch (error) {
      console.error('Failed to save:', error)
      alert('Failed to save image')
    } finally {
      setProcessing(false)
    }
  }

  const handleDownload = () => {
    if (!canvas) return

    const dataURL = canvas.toDataURL({
      format: 'png',
      quality: 1,
    })
    const link = document.createElement('a')
    link.download = 'edited-image.png'
    link.href = dataURL
    link.click()
  }

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-900 flex items-center justify-center">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
          <p className="mt-4 text-gray-400">Loading editor...</p>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-slate-900">
      {/* Toolbar */}
      <div className="bg-gray-800 border-b border-gray-700 p-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <div className="flex items-center space-x-4">
            <button
              onClick={() => navigate('/dashboard')}
              className="flex items-center space-x-2 px-4 py-2 bg-gray-700 hover:bg-gray-600 text-white rounded-lg transition-colors"
            >
              <ArrowLeft className="w-4 h-4" />
              <span>Back</span>
            </button>

            <div className="h-8 w-px bg-gray-700" />

            <button
              onClick={() => undo()}
              disabled={!canUndo()}
              className="p-2 bg-gray-700 hover:bg-gray-600 disabled:opacity-50 disabled:cursor-not-allowed text-white rounded-lg transition-colors"
              title="Undo"
            >
              <Undo className="w-5 h-5" />
            </button>

            <button
              onClick={() => redo()}
              disabled={!canRedo()}
              className="p-2 bg-gray-700 hover:bg-gray-600 disabled:opacity-50 disabled:cursor-not-allowed text-white rounded-lg transition-colors"
              title="Redo"
            >
              <Redo className="w-5 h-5" />
            </button>
          </div>

          <div className="flex items-center space-x-2">
            <button
              onClick={handleSave}
              disabled={processing}
              className="btn-primary disabled:opacity-50"
            >
              {processing ? 'Processing...' : 'Save to Server'}
            </button>
            <button onClick={handleDownload} className="btn-secondary">
              <Download className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      <div className="flex">
        {/* Sidebar */}
        <div className="w-64 bg-gray-800 border-r border-gray-700 p-4 space-y-6 overflow-y-auto" style={{ height: 'calc(100vh - 128px)' }}>
          <div>
            <h3 className="text-sm font-semibold text-gray-400 uppercase mb-3">Transform</h3>
            <div className="space-y-2">
              <button
                onClick={handleRotate}
                className="w-full flex items-center space-x-3 px-4 py-2 bg-gray-700 hover:bg-gray-600 text-white rounded-lg transition-colors"
              >
                <RotateCw className="w-4 h-4" />
                <span>Rotate 90°</span>
              </button>
              <button
                onClick={handleFlipHorizontal}
                className="w-full flex items-center space-x-3 px-4 py-2 bg-gray-700 hover:bg-gray-600 text-white rounded-lg transition-colors"
              >
                <FlipHorizontal className="w-4 h-4" />
                <span>Flip Horizontal</span>
              </button>
              <button
                onClick={handleFlipVertical}
                className="w-full flex items-center space-x-3 px-4 py-2 bg-gray-700 hover:bg-gray-600 text-white rounded-lg transition-colors"
              >
                <FlipVertical className="w-4 h-4" />
                <span>Flip Vertical</span>
              </button>
            </div>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-gray-400 uppercase mb-3">Adjustments</h3>
            <div className="space-y-3">
              <div>
                <label className="flex items-center space-x-2 text-sm text-gray-300 mb-2">
                  <Sun className="w-4 h-4" />
                  <span>Brightness</span>
                </label>
                <input
                  type="range"
                  min="0"
                  max="2"
                  step="0.1"
                  value={brightness}
                  onChange={(e) => handleBrightnessChange(parseFloat(e.target.value))}
                  onMouseUp={applyBrightness}
                  className="w-full"
                />
                <div className="flex justify-between text-xs text-gray-500 mt-1">
                  <span>Dark</span>
                  <span>Bright</span>
                </div>
              </div>
            </div>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-gray-400 uppercase mb-3">Filters</h3>
            <div className="space-y-2">
              <button
                onClick={() => applyFilter('')}
                className={`w-full px-4 py-2 text-left rounded-lg transition-colors ${
                  selectedFilter === '' ? 'bg-blue-600 text-white' : 'bg-gray-700 hover:bg-gray-600 text-white'
                }`}
              >
                Original
              </button>
              <button
                onClick={() => applyFilter('grayscale')}
                className={`w-full px-4 py-2 text-left rounded-lg transition-colors ${
                  selectedFilter === 'grayscale' ? 'bg-blue-600 text-white' : 'bg-gray-700 hover:bg-gray-600 text-white'
                }`}
              >
                Grayscale
              </button>
              <button
                onClick={() => applyFilter('sepia')}
                className={`w-full px-4 py-2 text-left rounded-lg transition-colors ${
                  selectedFilter === 'sepia' ? 'bg-blue-600 text-white' : 'bg-gray-700 hover:bg-gray-600 text-white'
                }`}
              >
                Sepia
              </button>
              <button
                onClick={() => applyFilter('invert')}
                className={`w-full px-4 py-2 text-left rounded-lg transition-colors ${
                  selectedFilter === 'invert' ? 'bg-blue-600 text-white' : 'bg-gray-700 hover:bg-gray-600 text-white'
                }`}
              >
                Invert
              </button>
            </div>
          </div>
        </div>

        {/* Canvas Area */}
        <div className="flex-1 p-8 flex items-center justify-center">
          <div className="bg-gray-800 rounded-lg shadow-2xl p-4">
            <canvas ref={canvasRef} />
          </div>
        </div>
      </div>
    </div>
  )
}

