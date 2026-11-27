# Practica 3: sala de espera de urgencias

Aplicacion de consola para registrar pacientes, calcular su urgencia, gestionar
la sala de espera y consultar sus datos. La lista se implementa con un array
propio de 30 posiciones; no se usan `ArrayList` ni otras colecciones para
almacenar pacientes.

## Ejecutar

Desde PowerShell, situado en la carpeta `Lab-03`, compila el proyecto:

```text
New-Item -ItemType Directory -Force .\build | Out-Null
$sources = Get-ChildItem .\src\Model\*.java | ForEach-Object { $_.FullName }
$sources += (Resolve-Path .\src\Aplicación\App.java).Path
javac -encoding UTF-8 -d .\build $sources
```

Y ejecuta el menu:

```text
java -cp .\build Aplicación.App
```

El programa espera entrada de consola por lineas. En cualquier momento, elige
`0` en el menu principal para terminar.

## Opciones

El menu permite añadir pacientes de las cuatro especialidades, asignar el grado
calculado durante el triaje, incrementar la urgencia de todos, atender y retirar
al paciente mas urgente, guardar/cargar la sala serializada, importar pacientes
de texto, mostrar la lista y realizar las cinco consultas solicitadas.

El calculo base es `edad / 20.0`; ginecologia añade 0,3 por primer hijo y 0,5
por diabetes gestacional. Cardiologia añade 0,1 por cada bloque completo de
cinco minutos (por ejemplo, 22 minutos añaden 0,4). Los incrementos generales
por paso del tiempo se conservan en el paciente. El grado se mantiene dentro
del rango requerido de 0 a 5.

## Fichero de pacientes de prueba

La opcion 7 carga por defecto `files/pacientes_prueba.txt`. Se puede indicar
otra ruta. El fichero usa UTF-8, una persona por linea y `|` como separador:

```text
CATEGORIA|nombre|edad|alergia|datos especificos
```

Para ginecologia se añaden dos campos (`primer hijo|diabetes gestacional`).
Traumatologia usa la zona lesionada, cardiologia los minutos desde los sintomas
y otros una explicacion breve. Los booleanos aceptan `si/no` o `true/false`.
Las lineas vacias y las que empiezan por `#` se ignoran. La carga valida todo el
fichero antes de modificar la sala.

## Ficheros generados

- `files/sala_espera.ser`: sala serializada, creada al elegir guardar.
- `files/pacientes_atendidos.txt`: datos de los pacientes retirados, añadidos
  al atenderlos.
