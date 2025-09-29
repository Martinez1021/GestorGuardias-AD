🧑‍🏫 Sistema de Gestión de Cubrimientos de Guardia (Java)
Este proyecto implementa una herramienta en Java para automatizar la asignación de profesores sustitutos, optimizando la carga de trabajo entre el personal docente disponible. El sistema identifica al profesor menos cargado de sustituciones que esté libre en la franja horaria requerida y propone su asignación.

🛠️ Estructura y Funcionamiento
El sistema se basa en la lectura de archivos CSV para gestionar los horarios y el historial de sustituciones.

Requisitos de Archivo
El sistema opera con una ruta de trabajo fija (definida internamente en el código como C:\ejemplos) donde espera encontrar los siguientes archivos:

Archivos de Horario (.csv):

Cada profesor debe tener un archivo de horario con su nombre en minúsculas (ej: martinez.csv).

El formato de los archivos debe ser: Día en filas (Lunes a Viernes) y Horas en columnas (1ª a 6ª).

Los valores de las celdas deben indicar la actividad. El sistema considera como disponible (LIBRE, GUARDIA, ED, SX).

Archivo de Control (sustituciones_control.csv):

Este archivo se crea automáticamente al registrar la primera sustitución.

Contiene el historial de asignaciones y se utiliza para calcular la carga de sustituciones acumuladas de cada profesor.

Lógica de Asignación
El proceso principal de asignación (generarSustitutos) sigue esta lógica:

Validación de Franja: Comprueba si el día y la hora son válidos (Lunes-Viernes, 1ª-6ª).

Filtrado de Horarios: Itera sobre todos los archivos de horario, excluyendo al profesor ausente.

Detección de Disponibilidad: Para la franja dada, verifica si el profesor tiene una actividad considerada como libre (LIBRE, GUARDIA, ED, SX).

Ranking: Los profesores disponibles se listan y se ordenan de MENOR a MAYOR carga de sustituciones acumuladas, garantizando un reparto equitativo.

🚀 Cómo Ejecutar
1. Preparación del Entorno
Asegúrate de tener instalado Java (versión 8 o superior).

2. Configuración de Archivos
Crea la carpeta de trabajo fija y añade los archivos de horario necesarios:

Bash

C:\ejemplos
├── fernandez.csv
├── gomez.csv
└── rodriguez.csv
3. Compilación y Ejecución
Compila los archivos .java y ejecuta la clase principal:

Bash

# Compila los archivos
javac Main.java GestorSustituciones.java Profesor.java

# Ejecuta el programa principal
java Main
📋 Funcionalidades del Menú
Al ejecutar el programa, se presentará el menú principal:

Opción	Descripción
1	Registrar una Ausencia y Asignar Sustituto: Inicia el proceso de búsqueda, presenta al candidato con menor carga y permite registrar el servicio.
2	Consultar Historial Individual: Muestra el total de sustituciones que ha cubierto un profesor específico.
3	Ver Clasificación General (Ranking): Muestra una lista ordenada de todos los profesores según su carga de sustituciones (de mayor a menor).
0	Cerrar el Sistema: Finaliza la aplicación.
💻 Clases Principales
Clase	Responsabilidad
Main.java	Contiene el método main y maneja la interacción con el usuario (menú, entradas de teclado).
GestorSustituciones.java	Contiene toda la lógica de negocio: lectura/escritura de archivos, validación de horarios y generación del listado de sustitutos.
Profesor.java	Clase simple que encapsula los datos de un profesor (nombre y número de sustituciones) e implementa Comparable para facilitar la ordenación.
