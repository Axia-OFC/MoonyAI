# MoonyAI

Un asistente de IA ligero para Android que se integra con tu teléfono y guarda tus conversaciones de forma local.

**[Descargar APK (v0.2.0-beta)](../../releases/latest)** · [Política de privacidad](Política-de-privacidad.md) · [Términos de uso](Términos-de-uso.md) · [Aviso de terceros](AVISO-DE-TERCEROS.md)

---

### Sobre el proyecto

Empecé a crear MoonyAI hace unas dos semanas y estoy programando, probando y publicando toda la aplicación directamente desde mi celular, sin usar una PC. 

A diferencia de otros asistentes que son solo una página web envuelta en una app, Moony está pensado para interactuar con Android: puedes invocarlo con el botón de encendido, dejar que vea tu pantalla si le das permiso y pedirle acciones reales en el teléfono.

### Qué puede hacer ahora mismo

* **Llamada rápida y contexto de pantalla:** Invócalo sobre cualquier app con el botón de encendido para que lea lo que ves y te ayude al momento.
* **Acciones en Android:** Abre aplicaciones, configura alarmas o temporizadores, copia texto y guarda notas.
* **Moon Memory:** Recuerda datos entre chats. Todo se guarda en tu teléfono y puedes ver o borrar cada nota cuando quieras.
* **Confirmación de seguridad:** Si adjuntas una captura de pantalla o un archivo, te pide confirmación antes de ejecutar cualquier acción.
* **Voz propia:** Moony habla con una voz generada en mi servidor (puedes elegir entre varias) y te escucha con "Oír con Moony". Tu audio pasa por mi servidor y por Groq solo para convertirlo en texto y no se guarda. Si falla, usa el reconocimiento de voz de tu teléfono.
* **Personalización:** Modo oscuro en blanco y negro, tu nombre, y la longitud y el tono de las respuestas. Puedes fijar y renombrar chats.
* **Privacidad local:** Tu historial de chats y notas se queda únicamente en tu dispositivo; el servidor no almacena tus conversaciones ni tu audio.
* **Uso gratuito en beta:** Cada cuenta recibe 150 "lunitas" cada 6 horas (sin anuncios ni suscripciones).

### Capturas (Avance de la v0.2.0-beta, el diseño final cambió)

| Modo Morado | Modo Oscuro AMOLED | Ajustes y Memoria |
| :---: | :---: | :---: |
| <img src="https://github.com/user-attachments/assets/98df935b-8a79-49ad-85fd-9faac76fbf59" width="240"/> | <img src="https://github.com/user-attachments/assets/022e12c4-c845-48f8-908a-e0b0feb34109" width="220"/> | <img src="https://github.com/user-attachments/assets/c84fd12c-fab7-4e93-9805-a581c0318296" width="220"/> |

### Próximos pasos

* **v0.1.0-beta (Disponible):** Chat con IA, voz, alarmas, apertura de apps, lectura de pantalla y memoria local.
* **v0.2.0-beta (En pruebas finales):** Nueva interfaz, fuente Quicksand, modo oscuro en blanco y negro, panel lateral rediseñado, Personalización, voz mejorada, "Oír con Moony", asistente más fácil de activar y enlaces legales corregidos.
* **MCode (Próximamente):** Un asistente enfocado en programar desde el celular, inspirado en herramientas como Claude Code.

### Instalación

1. Entra a la sección de [**Releases**](../../releases).
2. Descarga el archivo `.apk` más reciente.
3. Ábrelo en tu Android (si es necesario, permite la instalación desde fuentes desconocidas) e inicia sesión con Google.

### Licencia y visibilidad

Este repositorio tiene código visible para que puedas revisar con transparencia cómo funciona la aplicación, pero **no es código abierto (Open Source)**. No está permitido reutilizar, modificar ni redistribuir este código sin autorización. Consulta [LICENSE.md](LICENSE.md) para más detalles. Las fuentes, voces e iconos de terceros conservan sus licencias: mira el [aviso de terceros](AVISO-DE-TERCEROS.md).

---

Si encuentras algún error o tienes sugerencias, puedes abrir un [Issue](../../issues) aquí mismo o escribir a `moony.supportcontact@gmail.com`.
