import { create } from 'zustand'
import { TransformOperation } from '../lib/api'

interface EditorState {
  currentImage: string | null
  imageId: string | null
  canvas: any | null
  history: string[]
  historyIndex: number
  transformPipeline: TransformOperation[]
  
  setCurrentImage: (url: string, id: string) => void
  setCanvas: (canvas: any) => void
  saveState: () => void
  undo: () => void
  redo: () => void
  canUndo: () => boolean
  canRedo: () => boolean
  addTransform: (operation: TransformOperation) => void
  clearTransforms: () => void
  reset: () => void
}

export const useEditorStore = create<EditorState>((set, get) => ({
  currentImage: null,
  imageId: null,
  canvas: null,
  history: [],
  historyIndex: -1,
  transformPipeline: [],
  
  setCurrentImage: (url, id) => set({ currentImage: url, imageId: id }),
  
  setCanvas: (canvas) => set({ canvas }),
  
  saveState: () => {
    const { canvas, history, historyIndex } = get()
    if (!canvas) return
    
    const json = JSON.stringify(canvas.toJSON())
    const newHistory = history.slice(0, historyIndex + 1)
    newHistory.push(json)
    
    set({
      history: newHistory,
      historyIndex: newHistory.length - 1,
    })
  },
  
  undo: () => {
    const { canvas, history, historyIndex } = get()
    if (!canvas || historyIndex <= 0) return
    
    const newIndex = historyIndex - 1
    canvas.loadFromJSON(JSON.parse(history[newIndex]), () => {
      canvas.renderAll()
    })
    
    set({ historyIndex: newIndex })
  },
  
  redo: () => {
    const { canvas, history, historyIndex } = get()
    if (!canvas || historyIndex >= history.length - 1) return
    
    const newIndex = historyIndex + 1
    canvas.loadFromJSON(JSON.parse(history[newIndex]), () => {
      canvas.renderAll()
    })
    
    set({ historyIndex: newIndex })
  },
  
  canUndo: () => {
    const { historyIndex } = get()
    return historyIndex > 0
  },
  
  canRedo: () => {
    const { history, historyIndex } = get()
    return historyIndex < history.length - 1
  },
  
  addTransform: (operation) => {
    set((state) => ({
      transformPipeline: [...state.transformPipeline, operation],
    }))
  },
  
  clearTransforms: () => set({ transformPipeline: [] }),
  
  reset: () => set({
    currentImage: null,
    imageId: null,
    canvas: null,
    history: [],
    historyIndex: -1,
    transformPipeline: [],
  }),
}))

