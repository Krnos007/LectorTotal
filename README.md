# LectorTotal

Lector offline-first de novelas, PDF, EPUB, TXT y DOCX con traducción (ML Kit) y TTS.

**No necesitas Android Studio ni PC.** Se compila en GitHub Actions y descargas el APK desde el teléfono.

---

## Cómo obtener el APK (solo con el teléfono)

### 1. Crear repositorio en GitHub
1. Entra en https://github.com/new
2. Nombre: `LectorTotal` (o el que quieras)
3. Público o privado
4. **No** marques "Add a README"

### 2. Subir el proyecto
1. Abre el repositorio vacío
2. Pulsa **"uploading an existing file"**
3. Descomprime este ZIP en tu teléfono
4. Arrastra **todo el contenido** de la carpeta (archivos y carpetas) a GitHub
5. Commit changes

### 3. Compilar
1. Ve a la pestaña **Actions**
2. Selecciona **Build Debug APK**
3. Pulsa **Run workflow** → **Run workflow**
4. Espera 2-5 minutos (sale en verde)
5. Entra en el run → sección **Artifacts**
6. Descarga **LectorTotal-debug**
7. Dentro del ZIP está el `.apk`

### 4. Instalar
- Transfiere el APK al teléfono
- Activa "Instalar apps de orígenes desconocidos" si hace falta
- Abre el APK e instala

---

## Estructura
- `androidApp/` → aplicación Android
- `shared/` → código compartido (Compose Multiplatform + Room + lógica)
- `.github/workflows/build-apk.yml` → workflow de compilación
