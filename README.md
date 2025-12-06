# AquaSafe 💧

Proyecto de título — Ingeniería en Informática (INACAP)

Aplicación móvil Android para monitorear la calidad del agua en tiempo real mediante sensores IoT (ESP32/ESP8266) y Firebase Realtime Database.

---

## 🗂️ Tabla de contenidos

1. [Introducción](#1-introducción)
2. [Definición del problema](#2-definición-del-problema)
3. [Objetivo](#3-objetivo)
4. [Descripción del sistema](#4-descripción-del-sistema-a-desarrollar)
5. [Arquitectura y tecnologías](#5-arquitectura-y-tecnologías)
6. [Funcionalidades principales](#6-funcionalidades-principales)
7. [Prototipos](#7-prototipos)
8. [Diseño Material Design](#8-diseño-en-material-design)
9. [Implementación base de datos en tiempo real](#9-implementación-de-base-de-datos-en-tiempo-real)
10. [Vista esquemática Arduino](#10-vista-esquemática-de-herramientas-de-arduino)
11. [Buenas prácticas y seguridad](#11-buenas-prácticas-y-seguridad)
12. [Flujo de desarrollo y pruebas](#12-flujo-de-desarrollo-y-pruebas)
13. [Requerimientos y configuración](#13-requerimientos-y-configuración)
14. [Roadmap sugerido](#14-roadmap-sugerido)
15. [Autor](#15-autor)

---

## 1. 📖 Introducción

En Chile, el acceso al agua potable ha sido un desafío creciente. Esta crisis se agrava por el cambio climático, la sobreexplotación y la falta de infraestructura. Este proyecto propone una app móvil conectada a sensores Arduino/IoT para medir parámetros como **pH**, **turbidez**, **nivel de agua** y **conductividad**, permitiendo el monitoreo en tiempo real.

## 2. ⚠️ Definición del problema

La escasez de agua potable y la falta de monitoreo accesible genera problemas de salud y deficiencias en procesos de potabilización. Se necesita una herramienta para control y recomendaciones en tiempo real, con telemetría confiable y alertas oportunas.

## 3. 🎯 Objetivo

### General

Desarrollar una app móvil con sensores conectados a Arduino/ESP32 para monitorear la calidad del agua en tiempo real y entregar alertas accionables.

### Específicos

- Implementar sensores de pH, turbidez, nivel y conductividad.
- Desarrollar una interfaz intuitiva.
- Integrar recomendaciones automáticas.
- Validar el sistema en entornos reales.

## 4. ⚙️ Descripción del sistema a desarrollar

### 4.1 Experiencia de usuario

La app permite:
- Emparejar dispositivo IoT con la cuenta del usuario.
- Visualizar mediciones actuales y tendencias.
- Recibir avisos cuando los parámetros superan umbrales configurados.
- Revisar históricos y obtener sugerencias de uso según calidad del agua.

### 4.2 Diagrama de clases

![imagen](https://github.com/user-attachments/assets/d098617d-403b-46c0-8071-5dc8e108fe6a)

### 4.3 Controladores

#### Usuario

![imagen](https://github.com/user-attachments/assets/0fbb4666-4bea-4a0b-8a40-e420aec3194d)

- **listaUsuarios**: lista de usuarios
- **verificarUsuario()**: valida credenciales
- **agregarUsuario()**: añade nuevos usuarios
- **getUsuarios()**: devuelve la lista

#### Dispositivo

![imagen](https://github.com/user-attachments/assets/3fa96299-aaf3-4753-9efb-7231d41fea92)

- **listaDispositivos**: contiene dispositivos
- **obtenerDispositivos()**: muestra la lista
- **agregarDispositivo()**: añade nuevos sensores

## 5. 🛠️ Arquitectura y tecnologías

### General

- **Capa IoT:** Sensores de pH, turbidez, nivel y conductividad (ESP32/ESP8266) vía Wi-Fi.
- **Backend:** Firebase Realtime Database con reglas de seguridad.
- **App móvil (Android):** Java, visualización de métricas, alarmas y gráficos.

### Tecnologías

- Java (Android)
- Firebase Realtime Database
- XML para layouts
- ESP32/ESP8266 (integración)
- Arduino IDE, Android Studio

## 6. ✨ Funcionalidades principales

- Registro y emparejamiento de dispositivos IoT
- Monitoreo de datos en tiempo real + históricos
- Alertas/notificaciones según umbrales configurados
- CRUD de dispositivos desde la app

## 7. 🧩 Prototipos

![imagen](https://github.com/user-attachments/assets/20e24bac-0f35-43c2-8982-0a2cf098d2f9)
![imagen](https://github.com/user-attachments/assets/78bf9a36-e5f3-41db-9ce4-742af1085cc2)
- Pantalla de inicio
- Login

![imagen](https://github.com/user-attachments/assets/de36f246-1fa7-4482-82b6-ade0edb336b4)
- Lista de dispositivos
- Vista de mediciones

![imagen](https://github.com/user-attachments/assets/cbd030a7-027d-4016-8650-a272cc83ead8)
- Agregar / Editar / Eliminar dispositivos

## 8. 🖌️ Diseño en Material Design

### Login
![imagen](https://github.com/user-attachments/assets/a8a5fe83-d96a-4c99-83e6-f071453cf22b)

### Lista de dispositivos
![imagen](https://github.com/user-attachments/assets/20404b45-389b-43e8-a8ba-af392a676f24)

### Mediciones simuladas
![imagen](https://github.com/user-attachments/assets/da1b84b9-0c38-4293-9398-38ceaade8476)
![imagen](https://github.com/user-attachments/assets/ff2456ad-8e4e-49ea-824b-14c9f3317d59)
![imagen](https://github.com/user-attachments/assets/b0f0815c-1e8b-40e8-9407-cb1f5a46ccaa)

### Agregar/Editar dispositivo
![imagen](https://github.com/user-attachments/assets/2aa8610d-6791-48c3-9db6-7f73600c48d8)
![imagen](https://github.com/user-attachments/assets/3a54be41-af07-4215-9ba7-a3be161b8309)

## 9. 🗄️ Implementación base de datos en tiempo real

### Firebase Real Time Database

![imagen](https://github.com/user-attachments/assets/b3cd90f5-1860-4361-b4d3-9f2e50f6d788)

Se usa para:
- Almacenar datos en tiempo real
- CRUD de dispositivos
- Simular/actualizar mediciones

## 10. 📡 Vista esquemática Arduino

![imagen](https://github.com/user-attachments/assets/7fc59d41-65ea-4f89-92d4-9e74d561e1f7)

**Componentes:**
- ESP32
- 2x Potenciómetros de 10k
- Sensor de pH
- Protoboard
- Cables jumpers

## 11. 🛡️ Buenas prácticas y seguridad

- **Gestión de secretos:** Mantén tokens/Firebase hosts fuera del código; usa backend o Cloud Functions, solo por HTTPS.
- **Autenticación:** Usa Firebase Auth y reglas de seguridad que validen `uid` y permisos por dispositivo.
- **Ciclo de vida listeners:** Registra/remueve `ValueEventListener` en `onStart/onStop`.
- **Modelado historial:** Usa tipos fuertes (`Map<String, Medicion>`) con marca de tiempo y última lectura persistida.
- **UX coherente:** Usa umbrales parametrizados, `DiffUtil` y fechas relativas (“hace 2 min”) en UI.

## 12. 🛠️ Flujo de desarrollo y pruebas

1. **Clonar y preparar entorno**
   ```bash
   ./gradlew clean
   ```
2. **Configurar Firebase:** agrega `google-services.json` y define reglas de seguridad.
3. **Ejecuta la app:** Android Studio o `./gradlew assembleDebug`.
4. **Pruebas sugeridas:**
   - Emparejar un dispositivo y validar lecturas.
   - Simular pérdida de conexión.
   - CRUD de dispositivos y confirmar en Firebase.

## 13. 💻 Requerimientos y configuración

- Android Studio Hedgehog o superior
- SDK Android 24+ y JDK 17
- Cuenta de Firebase con Realtime Database
- Archivo `google-services.json` en `app/` (no versionado)
- Variables sensibles fuera del repo (Gradle local o CI secrets)

**Pasos:**
1. Crear proyecto en Firebase y habilitar Realtime Database.
2. Descargar `google-services.json` y ubicarlo en `app/`.
3. Ajusta `applicationId` en `app/build.gradle` si aplica.
4. Sincroniza y ejecuta en dispositivo físico/emulador.

## 14. 🗺️ Roadmap sugerido

- Migrar autenticación a Firebase Auth con roles y reglas avanzadas
- Gráficos con eje temporal y almacenamiento histórico consolidado
- Notificaciones push para alertas críticas
- Pruebas instrumentadas: login, emparejamiento, métricas
- Scripts para provisión IoT (firmware + Wi-Fi provisioning)

---

## 15. 👨‍💻 Autor

Benjamin Abraham Diego Arriagada Achavar  
Jorge Andre Castro Arteaga
