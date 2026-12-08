# Aplicar y subir

```bash
pkg install -y unzip git
termux-setup-storage
rm -rf ~/pimluno_zip && unzip ~/storage/downloads/pimluno_v2.zip -d ~/pimluno_zip
cd ~/pimluno            # tu clon del repositorio
git switch main && git pull
git switch letras-completas 2>/dev/null || git switch -c letras-completas
bash ~/pimluno_zip/pimluno_actualizado/implementar_pimluno.sh "$PWD"
git status && git diff --stat
git add -A
git commit -m "Completa alfabetos ES/EN y separa la Ñ por idioma"
git push -u origin letras-completas
```

Abre un Pull Request en GitHub: Android CI se ejecuta solo. Cuando termine en verde,
descarga **pimluno-debug-apk** en la sección Artifacts de esa ejecución.
