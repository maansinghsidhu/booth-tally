# Política de privacidad — BoothTally

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Contacto:** maanindersinghsidhu@gmail.com  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Funcionamiento offline y sin cuentas obligatorias
BoothTally funciona 100% offline para registrar ventas de mercado, inventario de SKU, tarifas de stand y exportaciones CSV. Nunca se te exige crear una cuenta o iniciar sesión para usar la aplicación principal.

## 2. Datos almacenados localmente en tu dispositivo
Los eventos de mercado, precios de SKU, costos, recuentos de stock y registros de ventas táctiles se almacenan localmente en una base de datos Room cifrada en reposo y en las preferencias DataStore de tu dispositivo.

## 3. Sincronización en la nube opcional y asesoramiento de IA (Pro)
- **Inicio de sesión opcional con Google y sincronización en Cloud Firestore**: Solo se activa si inicias sesión explícitamente con Google en Ajustes. Los registros sincronizados se almacenan en Cloud Firestore bajo tu ID de usuario autenticado (`/users/{uid}/...`).
- **Asesor de reabastecimiento y precios Gemini**: Solo envía métricas anónimas de rendimiento de SKU y una foto de la mesa opcional que elijas mediante el selector de fotos de Android sin permisos especiales al pulsar "Analizar rendimiento en el mercado".
- **Google Play Billing**: Las suscripciones y compras vitalicias se procesan de forma segura mediante Google Play. BoothTally nunca ve ni almacena los datos de tu tarjeta de pago.

## 4. Permisos y anuncios
BoothTally contiene **cero anuncios**, **cero rastreadores de terceros** y solicita **cero permisos de ejecución invasivos** (sin acceso a cámara, contactos o ubicación).

## 5. Eliminación y contacto
Puedes cerrar sesión, eliminar datos locales borrando el almacenamiento de la aplicación o solicitar la eliminación de los registros sincronizados en la nube en cualquier momento enviando un correo a `maanindersinghsidhu@gmail.com`.
