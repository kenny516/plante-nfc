from pathlib import Path
import subprocess
project = Path(__file__).resolve().parent.parent
sources = str(project / 'docs' / 'diagrammes' / '*.puml')
for output_format in ('-tsvg', '-tpng'):
    subprocess.run(['java', '-Djava.awt.headless=true', '-jar', str(project / 'tools' / 'plantuml.jar'), '-charset', 'UTF-8', output_format, sources], check=True)
print(str(len(list((project / 'docs' / 'diagrammes').glob('*.puml')))) + ' diagrammes UML générés en SVG et PNG.')
