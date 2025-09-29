# 🧑‍🏫 Sistema de Gestión de Cubrimientos de Guardia (Java)

Una aplicación en Java diseñada para automatizar y optimizar la asignación de profesores sustitutos. El sistema promueve un **reparto equitativo de la carga de sustituciones** al priorizar al docente disponible que tenga el menor número de servicios acumulados.

---

## ✨ Características Principales

* **Asignación Inteligente:** Propone al sustituto con la **menor carga** histórica.
* **Ranking de Carga:** Muestra una clasificación general de servicios de guardia cubiertos por cada profesor.
* **Persistencia de Datos:** Utiliza archivos CSV para gestionar horarios y mantener un historial de sustituciones.
* **Disponibilidad Flexible:** Considera como disponible (`LIBRE`, `GUARDIA`, `ED`, `SX`) cualquier profesor en la franja requerida.

---

## 🏗️ Estructura del Proyecto

El sistema está dividido en tres componentes principales:

| Clase | Función |
| :--- | :--- |
| **`Main.java`** | La interfaz principal. Contiene el menú de usuario y maneja las entradas/salidas (`Scanner`). |
| **`GestorSustituciones.java`** | La lógica central. Gestiona la lectura de horarios, el cálculo de disponibilidad, la gestión del *ranking* y la manipulación del archivo de control. |
| **`Profesor.java`** | Un modelo de datos simple que representa a un profesor con su nombre y el contador de servicios acumulados. Implementa `Comparable` para la ordenación. |

---

## ⚙️ Configuración y Requisitos

Para que el programa funcione, es indispensable establecer correctamente la estructura de archivos en el sistema operativo.

### 1. Ruta de Trabajo Fija

El programa está configurado internamente para operar en la siguiente ruta:

```bash
C:\ejemplos
