import os
from pathlib import Path
from rembg import remove
from PIL import Image

def process_images():
    assets_dir = Path("Imagenes a usar")
    output_dir = Path("../../app/src/main/res/drawable")
    output_dir.mkdir(parents=True, exist_ok=True)
    
    print(f"Buscando imágenes en {assets_dir.absolute()}...")
    
    # Process each image
    for i, img_path in enumerate(assets_dir.glob("*.png")):
        try:
            print(f"Procesando {img_path.name}...")
            # Use simple names like 'exercise_asset_1.png'
            out_name = f"exercise_asset_{i+1}.png"
            out_path = output_dir / out_name
            
            with open(img_path, 'rb') as i_file:
                input_data = i_file.read()
                
            # Remove background
            output_data = remove(input_data)
            
            with open(out_path, 'wb') as o_file:
                o_file.write(output_data)
                
            print(f"Guardado como {out_name}")
        except Exception as e:
            print(f"Error con {img_path.name}: {e}")

if __name__ == "__main__":
    process_images()
