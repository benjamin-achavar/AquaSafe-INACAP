 (cd "$(git rev-parse --show-toplevel)" && git apply --3way <<'EOF' 
diff --git a/README.md b/README.md
index 935b29ba746ef945187213f368306fe4ace26185..b909b63202b2c5555955fb0254b1cc3a8642420f 100644
--- a/README.md
+++ b/README.md
@@ -1,164 +1,220 @@
 # AquaSafe 💧
 
 Proyecto de título - Ingeniería en Informática (INACAP)
 
-## Descripción
-AquaSafe es una aplicación que permite monitorear la calidad del agua en tiempo real usando sensores conectados a una plataforma móvil.
-
-## Tecnologías utilizadas
-- Java (Android)
-- Firebase
-- Realtime Database
-- XML
-- Sensor Node ESP8266 (integración)
-
-## Funcionalidades
-- Registro de dispositivos
-- Monitoreo de datos en tiempo real
-- Análisis básico de calidad de agua
-- Alertas y notificaciones
-## Contenido
-
-1. [Introducción](#1-introducción)  
-2. [Definición del Problema](#2-definición-del-problema)  
-3. [Objetivo](#3-objetivo)  
-4. [Descripción del Sistema a Desarrollar](#4-descripción-del-sistema-a-desarrollar)  
-5. [Herramientas](#5-herramientas)  
-6. [Prototipos](#6-prototipos)  
-7. [Diseño en Material Design](#7-diseño-en-material-design)  
-8. [Implementación de base de datos en tiempo real](#8-implementación-de-base-de-datos-en-tiempo-real)  
-9. [Vista esquemática de herramientas de Arduino](#9-vista-esquemática-de-herramientas-de-arduino)  
+Aplicación móvil Android para monitorear la calidad del agua en tiempo real mediante sensores IoT (ESP32/ESP8266) y Firebase
+Realtime Database. Este README ofrece una visión profesional del alcance, arquitectura, procesos y lineamientos para facilitar
+la colaboración y el mantenimiento continuo.
+
+## Tabla de contenidos
+1. [Introducción](#1-introducción)
+2. [Definición del Problema](#2-definición-del-problema)
+3. [Objetivo](#3-objetivo)
+4. [Descripción del Sistema a Desarrollar](#4-descripción-del-sistema-a-desarrollar)
+5. [Arquitectura y Tecnologías](#5-arquitectura-y-tecnologías)
+6. [Funcionalidades principales](#6-funcionalidades-principales)
+7. [Prototipos](#7-prototipos)
+8. [Diseño en Material Design](#8-diseño-en-material-design)
+9. [Implementación de base de datos en tiempo real](#9-implementación-de-base-de-datos-en-tiempo-real)
+10. [Vista esquemática de herramientas de Arduino](#10-vista-esquemática-de-herramientas-de-arduino)
+11. [Buenas prácticas y seguridad](#11-buenas-prácticas-y-seguridad)
+12. [Flujo de desarrollo y pruebas](#12-flujo-de-desarrollo-y-pruebas)
+13. [Requerimientos y configuración](#13-requerimientos-y-configuración)
+14. [Roadmap sugerido](#14-roadmap-sugerido)
+15. [Autor](#15-autor)
 
 ---
 
 ## 1. Introducción
 
-En Chile, el acceso al agua potable ha sido un desafío creciente. Esta crisis se agrava por el cambio climático, la sobreexplotación y la falta de infraestructura. Este proyecto propone una app móvil conectada a sensores Arduino para medir parámetros como pH, turbidez, nivel de agua y conductividad, con el fin de monitorear la calidad del agua en tiempo real.
+En Chile, el acceso al agua potable ha sido un desafío creciente. Esta crisis se agrava por el cambio climático, la
+sobreexplotación y la falta de infraestructura. Este proyecto propone una app móvil conectada a sensores Arduino para medir
+parámetros como pH, turbidez, nivel de agua y conductividad, con el fin de monitorear la calidad del agua en tiempo real.
 
 ## 2. Definición del Problema
 
-La escasez de agua potable y la falta de monitoreo accesible genera problemas de salud y deficiencias en procesos de potabilización. Se necesita una herramienta que proporcione control y recomendaciones en tiempo real.
+La escasez de agua potable y la falta de monitoreo accesible genera problemas de salud y deficiencias en procesos de
+potabilización. Se necesita una herramienta que proporcione control y recomendaciones en tiempo real, con telemetría confiable
+y alertas oportunas.
 
 ## 3. Objetivo
 
 ### 3.1 General
 
-Desarrollar una app móvil con sensores conectados a Arduino para monitorear la calidad del agua en tiempo real.
+Desarrollar una app móvil con sensores conectados a Arduino/ESP32 para monitorear la calidad del agua en tiempo real y entregar
+alertas accionables.
 
 ### 3.2 Específicos
 
-- Implementar sensores de pH, turbidez, nivel y conductividad.  
-- Desarrollar una interfaz intuitiva.  
-- Integrar recomendaciones automáticas.  
+- Implementar sensores de pH, turbidez, nivel y conductividad.
+- Desarrollar una interfaz intuitiva.
+- Integrar recomendaciones automáticas.
 - Validar el sistema en entornos reales.
 
 ## 4. Descripción del Sistema a Desarrollar
 
 ### 4.1 Experiencia de Usuario Final
 
-La app es intuitiva y permite ver los datos en tiempo real, recibir alertas y sugerencias de uso según la calidad del agua.
+La app es intuitiva y permite ver los datos en tiempo real, recibir alertas, revisar históricos y obtener sugerencias de uso
+según la calidad del agua. El flujo principal es:
+
+1. Emparejar un dispositivo IoT con la cuenta del usuario.
+2. Visualizar mediciones actuales y tendencias.
+3. Recibir avisos cuando los parámetros superan umbrales configurados.
 
 ### 4.2 Diagrama de Clases
 
 ![imagen](https://github.com/user-attachments/assets/d098617d-403b-46c0-8071-5dc8e108fe6a)
 
 ### 4.3 Controladores
 
 #### 4.3.1 UsuarioController
 
 ![imagen](https://github.com/user-attachments/assets/0fbb4666-4bea-4a0b-8a40-e420aec3194d)
 
-- **listaUsuarios**: lista de usuarios.  
-- **verificarUsuario()**: valida credenciales.  
-- **agregarUsuario()**: añade usuarios nuevos.  
+- **listaUsuarios**: lista de usuarios.
+- **verificarUsuario()**: valida credenciales.
+- **agregarUsuario()**: añade usuarios nuevos.
 - **getUsuarios()**: devuelve la lista.
 
 #### 4.3.2 DispositivoController
 
 ![imagen](https://github.com/user-attachments/assets/3fa96299-aaf3-4753-9efb-7231d41fea92)
 
-- **listaDispositivos**: contiene dispositivos.  
-- **obtenerDispositivos()**: muestra la lista.  
+- **listaDispositivos**: contiene dispositivos.
+- **obtenerDispositivos()**: muestra la lista.
 - **agregarDispositivo()**: añade nuevos sensores.
 
-## 5. Herramientas
-
-### 5.1 Dispositivos y Sensores
+## 5. Arquitectura y Tecnologías
 
-- Sensor de pH  
-- Sensor de Turbidez  
-- Sensor de Nivel  
-- Sensor de Conductividad  
-Todos conectados a una placa Arduino.
+### 5.1 Arquitectura general
+- **Capa IoT**: sensores de pH, turbidez, nivel y conductividad montados sobre ESP32/ESP8266, enviando lecturas por Wi-Fi.
+- **Backend**: Firebase Realtime Database para persistencia y sincronización; reglas de seguridad para proteger la lectura y
+  escritura por usuario autenticado.
+- **Cliente móvil (Android)**: aplicación nativa en Java que consume Firebase y visualiza métricas, alarmas y gráficos.
 
-### 5.2 IDE de Desarrollo
+### 5.2 Tecnologías utilizadas
+- Java (Android)
+- Firebase Realtime Database
+- XML para layouts Android
+- Sensor Node ESP32/ESP8266 (integración)
+- Arduino IDE y Android Studio
 
-- **Arduino IDE**: para sensores.  
-- **Android Studio**: desarrollo de app.  
-- **Firebase**: backend y base de datos en tiempo real.
+## 6. Funcionalidades principales
+- Registro y emparejamiento de dispositivos IoT.
+- Monitoreo de datos en tiempo real con visualización histórica.
+- Alertas y notificaciones según umbrales configurados.
+- CRUD de dispositivos (crear, editar, eliminar) desde la app.
 
-## 6. Prototipos
+## 7. Prototipos
 
 ![imagen](https://github.com/user-attachments/assets/20e24bac-0f35-43c2-8982-0a2cf098d2f9)
 ![imagen](https://github.com/user-attachments/assets/78bf9a36-e5f3-41db-9ce4-742af1085cc2)
 
-- Pantalla de inicio  
+- Pantalla de inicio
 - Login
 
 ![imagen](https://github.com/user-attachments/assets/de36f246-1fa7-4482-82b6-ade0edb336b4)
 
-- Lista de dispositivos  
+- Lista de dispositivos
 - Vista de mediciones (colores e íconos)
 
 ![imagen](https://github.com/user-attachments/assets/cbd030a7-027d-4016-8650-a272cc83ead8)
 
 - Agregar / Editar / Eliminar dispositivos
 
-## 7. Diseño en Material Design
+## 8. Diseño en Material Design
 
-### 7.1 Diseño Funcional
+### 8.1 Diseño Funcional
 
 - **Login**
 ![imagen](https://github.com/user-attachments/assets/a8a5fe83-d96a-4c99-83e6-f071453cf22b)
- 
+
 - **Lista de Dispositivos**
 ![imagen](https://github.com/user-attachments/assets/20404b45-389b-43e8-a8ba-af392a676f24)
 
 - **Mediciones simuladas**
 ![imagen](https://github.com/user-attachments/assets/da1b84b9-0c38-4293-9398-38ceaade8476)
 ![imagen](https://github.com/user-attachments/assets/ff2456ad-8e4e-49ea-824b-14c9f3317d59)
 ![imagen](https://github.com/user-attachments/assets/b0f0815c-1e8b-40e8-9407-cb1f5a46ccaa)
 
 - **Agregar/Editar Dispositivo**
 ![imagen](https://github.com/user-attachments/assets/2aa8610d-6791-48c3-9db6-7f73600c48d8)
 ![imagen](https://github.com/user-attachments/assets/3a54be41-af07-4215-9ba7-a3be161b8309)
 
-## 8. Implementación de base de datos en tiempo real
+## 9. Implementación de base de datos en tiempo real
 
-### 8.1 Firebase Real Time Database
+### 9.1 Firebase Real Time Database
 
 ![imagen](https://github.com/user-attachments/assets/b3cd90f5-1860-4361-b4d3-9f2e50f6d788)
 
 Se utilizó para:
 
-- Almacenar datos en tiempo real.  
-- Crear, editar y eliminar dispositivos desde la app.  
+- Almacenar datos en tiempo real.
+- Crear, editar y eliminar dispositivos desde la app.
 - Simular y actualizar mediciones.
 
-## 9. Vista esquemática de herramientas de Arduino
+## 10. Vista esquemática de herramientas de Arduino
 
 ![imagen](https://github.com/user-attachments/assets/7fc59d41-65ea-4f89-92d4-9e74d561e1f7)
 
 Componentes utilizados:
 
-- ESP32  
-- 2x Potenciómetros de 10k  
-- Sensor de pH  
-- Protoboard  
+- ESP32
+- 2x Potenciómetros de 10k
+- Sensor de pH
+- Protoboard
 - Cables jumpers
 
----
+## 11. Buenas prácticas y seguridad
+
+- **Gestión de secretos y transporte seguro**: no incluir tokens ni hosts de Firebase en la app; exponerlos mediante un backend o
+  Cloud Functions y forzar HTTPS en todas las comunicaciones.
+- **Autenticación y reglas**: reemplazar credenciales embebidas por Firebase Auth; aplicar reglas de Realtime Database que
+  validen `uid` y permisos por dispositivo.
+- **Ciclo de vida de listeners**: registrar y remover `ValueEventListener` en `onStart/onStop` para evitar fugas y lecturas
+  innecesarias.
+- **Modelado de historial**: usar tipos fuertes (p. ej. `Map<String, Medicion>`) con marcas de tiempo y última lectura
+  persistida para mejorar gráficos y reglas de negocio.
+- **UX coherente**: parametrizar umbrales de “en línea”/“offline”, usar `DiffUtil` en listas y mostrar fechas relativas (“hace
+  2 min”) para consistencia.
+
+## 12. Flujo de desarrollo y pruebas
+
+1. **Clonar y preparar entorno**
+   ```bash
+   ./gradlew clean
+   ```
+2. **Configurar Firebase**: agregar `google-services.json` del proyecto y definir reglas de seguridad antes de compilar.
+3. **Ejecutar la app**: usar Android Studio o `./gradlew assembleDebug` para generar el APK.
+4. **Pruebas manuales sugeridas**:
+   - Emparejar un dispositivo y validar lecturas en tiempo real.
+   - Simular pérdida de conexión para verificar estados y alertas.
+   - Crear/editar/eliminar dispositivos y confirmar propagación en Firebase.
+
+## 13. Requerimientos y configuración
+
+- Android Studio Hedgehog o superior.
+- SDK Android 24+ y JDK 17.
+- Cuenta de Firebase con proyecto habilitado para Realtime Database.
+- Archivo `google-services.json` ubicado en `app/` (no se versiona por seguridad).
+- Variables sensibles gestionadas fuera del repositorio (por ejemplo, en Gradle properties locales o secrets de CI).
+
+Pasos de configuración mínima:
+
+1. Crear proyecto en Firebase y habilitar Realtime Database en modo seguro.
+2. Descargar `google-services.json` y colocarlo en `app/`.
+3. Ajustar el `applicationId` en `app/build.gradle` si se usa un identificador distinto.
+4. Sincronizar el proyecto en Android Studio y ejecutar en un dispositivo físico o emulador con Google Play Services.
+
+## 14. Roadmap sugerido
+
+- Migrar autenticación a Firebase Auth con roles básicos (admin/usuario) y reglas de seguridad asociadas.
+- Implementar gráficos con eje temporal real y almacenamiento de histórico consolidado.
+- Integrar notificaciones push para alertas críticas.
+- Añadir pruebas instrumentadas para flujos de login, emparejamiento y visualización de métricas.
+- Empaquetar scripts de aprovisionamiento del dispositivo IoT (firmware + Wi-Fi provisioning) para reducir fricción de despliegue.
+
+## 15. Autor
 
-**Aplicaciones móviles IoT**
-## Autor
 Benjamin Abraham Diego Arriagada Achavar - Jorge Andre Castro Arteaga
 
EOF
)
