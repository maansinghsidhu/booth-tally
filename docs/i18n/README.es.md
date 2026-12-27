# BoothTally — POS de feria artesanal y rastreador de equilibrio en vivo

**Registra cada venta offline. Observa cómo los costes del stand se cubren en directo.**

BoothTally es una aplicación Android diseñada específicamente para artesanos, ceramistas, veleros, joyeros y vendedores de mercados agrícolas que trabajan en zonas sin cobertura móvil en las ferias.

## Características principales
- **Cuadrícula táctil de un dedo**: Matriz táctil de SKU de alto contraste con descuento de stock atómico instantáneo y 1 toque para deshacer.
- **Termómetro de equilibrio de stand en vivo**: Indicador personalizado `Canvas` que realiza un seguimiento de los hitos desde `Tarifa y viaje cubiertos` -> `COGS cubierto` -> `Zona de beneficio neto`.
- **Nivel gratuito 100% offline**: Cero inicios de sesión obligatorios, cero anuncios, inicio en frío instantáneo, desglose de pagos en Efectivo, Tarjeta y Venmo, alertas de stock bajo y exportación CSV y de texto plano.
- **Nivel Pro (Google Play Billing v8)**:
  - **Asesor de reabastecimiento y precios Gemini 2.5 Flash** (analiza la velocidad de venta de SKU y una foto opcional de la mesa, con alternativa determinista offline).
  - **Inicio de sesión opcional con Google y sincronización en la nube multitenant** entre dispositivos auxiliares.
  - **PDF de P&L de temporada e impuesto sobre ventas listo para contabilidad**.
- **Superpoderes nativos de Android**: Widget de pantalla de inicio/bloqueo Jetpack Glance + accesos directos de aplicaciones.

## Compilación y verificación
La CI de Cloud ejecuta `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` y KVM Maestro E2E en GitHub Actions.
