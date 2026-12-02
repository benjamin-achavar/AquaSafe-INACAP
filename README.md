# AquaSafe 💧

[![Android](https://img.shields.io/badge/Android-API%2024--34-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Java-11-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20RTDB-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)
[![ESP32](https://img.shields.io/badge/IoT-ESP32%20%2F%20ESP8266-E7352C?style=for-the-badge&logo=espressif&logoColor=white)](https://www.espressif.com/)
[![Google Maps](https://img.shields.io/badge/Google%20Maps-SDK-4285F4?style=for-the-badge&logo=googlemaps&logoColor=white)](https://developers.google.com/maps)
[![MPAndroidChart](https://img.shields.io/badge/Charts-MPAndroidChart-2196F3?style=for-the-badge)](#módulos-implementados-en-la-app)
[![License: MIT](https://img.shields.io/badge/Licencia-MIT-yellow.svg?style=for-the-badge)](./LICENSE)

**Proyecto de Título — Ingeniería en Informática (INACAP)**  
Aplicación móvil Android desarrollada en **Java** para el monitoreo en tiempo real de la calidad del agua mediante sensores **IoT (ESP32 / ESP8266)**, **Firebase Realtime Database**, alertas inteligentes, geolocalización con **Google Maps** y panel administrativo.

---

## Tabla de Contenidos

- [Introducción](#introducción)
- [Definición del Problema y Objetivos](#definición-del-problema-y-objetivos)
- [Módulos Implementados en la App](#módulos-implementados-en-la-app)
- [Arquitectura y Tecnologías](#arquitectura-y-tecnologías)
- [Modelado y Controladores](#modelado-y-controladores)
- [Prototipos y Diseño Material Design](#prototipos-y-diseño-material-design)
- [Base de Datos en Tiempo Real y Hardware IoT](#base-de-datos-en-tiempo-real-y-hardware-iot)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Configuración Segura y Ejecución](#configuración-segura-y-ejecución)
- [Buenas Prácticas y Roadmap](#buenas-prácticas-y-roadmap)
- [Autores y Licencia](#autores-y-licencia)

---

## Introducción

En Chile, el acceso y control de la calidad del agua potable representa un desafío creciente debido al cambio climático, la sobreexplotación hídrica y las brechas de monitoreo continuo. **AquaSafe** propone una solución accesible basada en sensores conectados a microcontroladores **ESP32/ESP8266** para medir parámetros clave como **pH**, **turbidez**, **nivel de agua** y **conductividad**, entregando telemetría en tiempo real, gráficos históricos y alertas accionables directamente en dispositivos Android.

---

## Definición del Problema y Objetivos

La falta de monitoreo continuo y accesible dificulta la detección temprana de alteraciones en procesos de almacenamiento y potabilización de agua.

- **Objetivo General:** Desarrollar una aplicación móvil Android integrada con sensores IoT (Arduino/ESP32) y Firebase para monitorear la calidad del agua en tiempo real y emitir alertas oportunas.
- **Objetivos Específicos:**
  - Integrar lecturas de pH, turbidez, nivel y conductividad mediante ESP32/ESP8266.
  - Proveer una interfaz Material Design intuitiva para clientes y administradores.
  - Visualizar históricos con gráficos interactivos (`MPAndroidChart`) y ubicación de sensores en mapa (`Google Maps`).
  - Gestionar emparejamiento de dispositivos, notificaciones locales y control CRUD conectado a Firebase.

---

## Módulos Implementados en la App

| Módulo | Clases Principales | Funcionalidad |
| :--- | :--- | :--- |
| **Acceso y Autenticación** | `SplashActivity`, `LoginActivity`, `ConfirmacionCorreoActivity` | Inicio animado (Lottie), autenticación con Firebase Auth y verificación de correo. |
| **Dashboard e IoT** | `DashboardActivity`, `DispositivoActivity`, `DetalleDispositivoActivity`, `AgregarDispositivoActivity` | Listado de dispositivos vinculados, métricas en vivo y CRUD completo de sensores. |
| **Emparejamiento ESP32** | `PairEsp32Activity` | Flujo de vinculación del microcontrolador ESP32 mediante red HTTP/Volley. |
| **Históricos y Alertas** | `HistorialMedicionesActivity`, `NotificacionHelper`, `MedicionAdapter` | Registro histórico de mediciones y notificaciones automáticas al superar umbrales. |
| **Suite Administrativa** | `AdminClientesActivity`, `AdminDetalleClienteActivity`, `AdminMapaSensoresActivity`, `AdminGraficoDispositivoActivity` | Gestión de clientes, mapa geolocalizado de sensores con Google Maps y gráficos comparativos con MPAndroidChart. |

---

## Arquitectura y Tecnologías

- **Capa IoT:** Microcontroladores ESP32/ESP8266 con sensores de pH, turbidez, nivel y conductividad enviando telemetría vía Wi-Fi.
- **Backend Cloud:** Firebase Authentication + Firebase Realtime Database.
- **Cliente Móvil Android:** Java 11, Material Design, XML Layouts, CardView, Volley, Lottie, Google Maps SDK y MPAndroidChart.

---

## Modelado y Controladores

### Diagrama de Clases

![Diagrama de clases AquaSafe](https://github.com/user-attachments/assets/d098617d-403b-46c0-8071-5dc8e108fe6a)

### Controlador de Usuario

![Controlador Usuario](https://github.com/user-attachments/assets/0fbb4666-4bea-4a0b-8a40-e420aec3194d)

- `listaUsuarios`: colección de usuarios registrados.
- `verificarUsuario()`: valida credenciales de acceso.
- `agregarUsuario()`: registra nuevos usuarios.
- `getUsuarios()`: obtiene la lista de usuarios.

### Controlador de Dispositivo

![Controlador Dispositivo](https://github.com/user-attachments/assets/3fa96299-aaf3-4753-9efb-7231d41fea92)

- `listaDispositivos`: colección de sensores vinculados.
- `obtenerDispositivos()`: consulta y lista dispositivos.
- `agregarDispositivo()`: registra nuevos sensores IoT.

---

## Prototipos y Diseño Material Design

### Prototipos Iniciales

<p align="center">
  <img src="https://github.com/user-attachments/assets/78bf9a36-e5f3-41db-9ce4-742af1085cc2" width="230" alt="Prototipo Login" />
  <img src="https://github.com/user-attachments/assets/de36f246-1fa7-4482-82b6-ade0edb336b4" width="230" alt="Prototipo Dispositivos y Mediciones" />
  <img src="https://github.com/user-attachments/assets/cbd030a7-027d-4016-8650-a272cc83ead8" width="230" alt="Prototipo CRUD Dispositivos" />
</p>
<p align="center">
  <em>Login · Lista de dispositivos y mediciones · Agregar, editar y eliminar dispositivos</em>
</p>

### Pantallas Implementadas (Material Design)

#### Acceso y Lista de Dispositivos
<p align="center">
  <img src="https://github.com/user-attachments/assets/a8a5fe83-d96a-4c99-83e6-f071453cf22b" width="240" alt="Login Material Design" />
  <img src="https://github.com/user-attachments/assets/20404b45-389b-43e8-a8ba-af392a676f24" width="240" alt="Lista de dispositivos Material Design" />
</p>

#### Mediciones en Tiempo Real
<p align="center">
  <img src="https://github.com/user-attachments/assets/da1b84b9-0c38-4293-9398-38ceaade8476" width="220" alt="Mediciones 1" />
  <img src="https://github.com/user-attachments/assets/ff2456ad-8e4e-49ea-824b-14c9f3317d59" width="220" alt="Mediciones 2" />
  <img src="https://github.com/user-attachments/assets/b0f0815c-1e8b-40e8-9407-cb1f5a46ccaa" width="220" alt="Mediciones 3" />
</p>

#### Agregar y Editar Dispositivos
<p align="center">
  <img src="https://github.com/user-attachments/assets/2aa8610d-6791-48c3-9db6-7f73600c48d8" width="240" alt="Agregar dispositivo" />
  <img src="https://github.com/user-attachments/assets/3a54be41-af07-4215-9ba7-a3be161b8309" width="240" alt="Editar dispositivo" />
</p>

---

## Base de Datos en Tiempo Real y Hardware IoT

### Firebase Realtime Database

![Firebase Realtime Database](https://github.com/user-attachments/assets/b3cd90f5-1860-4361-b4d3-9f2e50f6d788)

Estructura utilizada para almacenar usuarios, dispositivos, coordenadas GPS, mediciones en vivo e históricos por sensor.

### Vista Esquemática Arduino / ESP32

![Vista esquemática Arduino ESP32](https://github.com/user-attachments/assets/7fc59d41-65ea-4f89-92d4-9e74d561e1f7)

**Componentes:** ESP32 · 2x Potenciómetros 10k · Sensor de pH · Protoboard · Cables jumpers.

---

## Estructura del Proyecto

```text
AquaSafe-INACAP/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/aquasafe/   # Activities, Adapters, Controllers y Modelos
│   │   ├── res/                         # Layouts XML, drawables, animaciones y menús
│   │   └── AndroidManifest.xml          # Permisos y placeholder seguro ${MAPS_API_KEY}
│   ├── build.gradle.kts                 # Dependencias y lectura de MAPS_API_KEY desde local.properties
│   └── google-services.json.example     # Plantilla de configuración Firebase (no versionar la real)
├── gradle/                              # Gradle Wrapper & Version Catalog
├── local.properties.example             # Plantilla de rutas SDK y clave de Google Maps
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE
└── README.md
```

---

## Configuración Segura y Ejecución

### Requisitos
- **Android Studio Hedgehog** o superior
- **Android SDK 24–34** y **JDK 11 / 17**
- Proyecto en **Firebase** (Authentication + Realtime Database) y clave de **Google Maps Android SDK**

### Pasos de Configuración Local

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/benjamin-achavar/AquaSafe-INACAP.git
   cd AquaSafe-INACAP
   ```

2. **Configurar variables locales y Google Maps API Key:**
   ```bash
   cp local.properties.example local.properties
   ```
   Edita `local.properties` con la ruta de tu Android SDK y tu clave `MAPS_API_KEY`.

3. **Configurar Firebase:**
   Descarga tu `google-services.json` real desde la consola de Firebase (puedes usar `app/google-services.json.example` como referencia) y guárdalo en `app/google-services.json` (archivo ignorado por Git).

4. **Compilar y ejecutar:**
   ```bash
   ./gradlew clean assembleDebug
   ```
   O abre el proyecto directamente en Android Studio y ejecútalo en un emulador o dispositivo físico.

---

## Buenas Prácticas y Roadmap

- **Seguridad:** Credenciales de Firebase y Google Maps externalizadas fuera del repositorio; gestión de ciclo de vida de `ValueEventListener` en `onStart`/`onStop`.
- **Próximas mejoras sugeridas:**
  - Reglas de seguridad granulares en Firebase por `uid` y rol administrador/cliente.
  - Notificaciones push mediante Firebase Cloud Messaging (FCM) para alertas críticas en segundo plano.
  - Pruebas instrumentadas automatizadas para flujos de login, emparejamiento ESP32 y lectura de gráficos.

---

## Autores y Licencia

- **Benjamín Abraham Diego Arriagada Achavar** — [@benjamin-achavar](https://github.com/benjamin-achavar)
- **Jorge André Castro Arteaga**

Distribuido bajo la licencia **MIT** ([LICENSE](./LICENSE)).
