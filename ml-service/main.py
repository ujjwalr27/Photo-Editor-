from fastapi import FastAPI, File, UploadFile, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel
from rembg import remove
from PIL import Image
import io
import numpy as np
import cv2
import logging

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(
    title="PhotoEditor ML Service",
    description="ML-powered image processing service for background removal and enhancements",
    version="1.0.0"
)

class ImageURL(BaseModel):
    image_url: str

class SuperResParams(BaseModel):
    image_url: str
    scale: int = 2

@app.get("/")
async def root():
    return {
        "message": "PhotoEditor ML Service",
        "version": "1.0.0",
        "endpoints": [
            "/remove-background",
            "/super-resolution",
            "/health"
        ]
    }

@app.get("/health")
async def health():
    return {"status": "healthy", "service": "ml-service"}

@app.post("/remove-background")
async def remove_background(file: UploadFile = File(...)):
    """
    Remove background from an uploaded image using U-2-Net model
    """
    try:
        logger.info(f"Processing background removal for: {file.filename}")
        
        # Read the uploaded image
        contents = await file.read()
        input_image = Image.open(io.BytesIO(contents))
        
        # Remove background
        output_image = remove(input_image)
        
        # Convert to bytes
        img_byte_arr = io.BytesIO()
        output_image.save(img_byte_arr, format='PNG')
        img_byte_arr.seek(0)
        
        logger.info("Background removal completed successfully")
        
        return Response(
            content=img_byte_arr.getvalue(),
            media_type="image/png",
            headers={"Content-Disposition": f"attachment; filename=nobg_{file.filename}"}
        )
        
    except Exception as e:
        logger.error(f"Error in background removal: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Background removal failed: {str(e)}")

@app.post("/super-resolution")
async def super_resolution(file: UploadFile = File(...), scale: int = 2):
    """
    Upscale image using interpolation (basic implementation)
    For production, use ESRGAN or Real-ESRGAN models
    """
    try:
        logger.info(f"Processing super-resolution for: {file.filename} with scale: {scale}")
        
        if scale not in [2, 4]:
            raise HTTPException(status_code=400, detail="Scale must be 2 or 4")
        
        # Read the uploaded image
        contents = await file.read()
        input_image = Image.open(io.BytesIO(contents))
        
        # Convert to numpy array
        img_array = np.array(input_image)
        
        # Upscale using Lanczos interpolation (high quality)
        new_width = img_array.shape[1] * scale
        new_height = img_array.shape[0] * scale
        
        upscaled = cv2.resize(
            img_array,
            (new_width, new_height),
            interpolation=cv2.INTER_LANCZOS4
        )
        
        # Apply sharpening filter
        kernel = np.array([[-1,-1,-1],
                          [-1, 9,-1],
                          [-1,-1,-1]])
        sharpened = cv2.filter2D(upscaled, -1, kernel)
        
        # Convert back to PIL Image
        output_image = Image.fromarray(sharpened)
        
        # Convert to bytes
        img_byte_arr = io.BytesIO()
        output_image.save(img_byte_arr, format='PNG')
        img_byte_arr.seek(0)
        
        logger.info("Super-resolution completed successfully")
        
        return Response(
            content=img_byte_arr.getvalue(),
            media_type="image/png",
            headers={"Content-Disposition": f"attachment; filename=upscaled_{file.filename}"}
        )
        
    except Exception as e:
        logger.error(f"Error in super-resolution: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Super-resolution failed: {str(e)}")

@app.post("/enhance")
async def enhance_image(file: UploadFile = File(...)):
    """
    Auto-enhance image (adjust contrast, brightness, sharpness)
    """
    try:
        logger.info(f"Processing image enhancement for: {file.filename}")
        
        # Read the uploaded image
        contents = await file.read()
        input_image = Image.open(io.BytesIO(contents))
        
        # Convert to numpy array
        img_array = np.array(input_image)
        
        # Convert to LAB color space for better processing
        lab = cv2.cvtColor(img_array, cv2.COLOR_RGB2LAB)
        l, a, b = cv2.split(lab)
        
        # Apply CLAHE (Contrast Limited Adaptive Histogram Equalization) to L channel
        clahe = cv2.createCLAHE(clipLimit=3.0, tileGridSize=(8, 8))
        l = clahe.apply(l)
        
        # Merge channels
        enhanced_lab = cv2.merge([l, a, b])
        
        # Convert back to RGB
        enhanced = cv2.cvtColor(enhanced_lab, cv2.COLOR_LAB2RGB)
        
        # Apply slight sharpening
        kernel = np.array([[0, -1, 0],
                          [-1, 5, -1],
                          [0, -1, 0]])
        sharpened = cv2.filter2D(enhanced, -1, kernel)
        
        # Convert back to PIL Image
        output_image = Image.fromarray(sharpened)
        
        # Convert to bytes
        img_byte_arr = io.BytesIO()
        output_image.save(img_byte_arr, format='PNG', quality=95)
        img_byte_arr.seek(0)
        
        logger.info("Image enhancement completed successfully")
        
        return Response(
            content=img_byte_arr.getvalue(),
            media_type="image/png",
            headers={"Content-Disposition": f"attachment; filename=enhanced_{file.filename}"}
        )
        
    except Exception as e:
        logger.error(f"Error in image enhancement: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Image enhancement failed: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)

