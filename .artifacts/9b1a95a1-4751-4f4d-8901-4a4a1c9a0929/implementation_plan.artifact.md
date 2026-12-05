# Plan de implementación: Finalización de la UI y Flujo de Navegación (Fase 2)

Este plan detalla los pasos para completar todas las pantallas y el flujo de navegación según la imagen de referencia "MOBILE NAVIGATION FLOW".

## User Review Required

> [!IMPORTANT]
> Se implementarán diseños altamente detallados para todas las pantallas restantes, incluyendo `Case Detail`, `Review Verification` y el flujo de `Logout`.
> Se crearán los iconos vectoriales necesarios que faltan para coincidir con la referencia.

## Proposed Changes

### [Iconografía y Recursos]

#### [NEW] Iconos Vectoriales
- `ic_menu.xml`, `ic_notifications.xml`, `ic_search.xml`, `ic_reports.xml`, `ic_alerts.xml`, `ic_tasks.xml`, `ic_info.xml`, `ic_back.xml`, `ic_more_vert.xml`, `ic_logout.xml`, `ic_profile.xml`, `ic_settings.xml`, `ic_help.xml`.

#### [NEW] Estados y Badges
- `status_badge_high.xml`, `status_badge_medium.xml`, `status_badge_low.xml`, `status_badge_info_requested.xml`.

### [Refinamiento de Pantallas]

#### [MODIFY] `fragment_home.xml`
- Añadir la tarjeta de "Average Review Time" con el indicador de tendencia.
- Mejorar la sección "Quick Actions" con los iconos correctos.
- Detallar los items de "Recent Cases" con el icono de información y estados precisos.

#### [MODIFY] `fragment_cases_list.xml`
- Implementar el diseño de item de caso completo: Prioridad (badge de color), cuenta, tipo, asignado y estado.

#### [NEW] `fragment_case_detail.xml`
- Secciones: Resumen, Información de Cuenta, Motivo de Verificación.
- Lista de Documentos: ID Card (Front/Back), Proof of Address con flechas de navegación.

#### [NEW] `fragment_review_verification.xml`
- Sistema de pestañas (Overview, Documents, Activity).
- Sección de Decisión con RadioButtons: Approve, Reject, Request Additional.
- Campo de comentarios obligatorio.

#### [NEW] `fragment_more.xml`
- Perfil de usuario (Avatar, Nombre, Rol, ID).
- Lista de opciones con iconos: Profile, Settings, Help, About, Logout.

### [Flujo de Logout]

#### [NEW] `dialog_logout_confirmation.xml`
- Diálogo personalizado con icono de logout y botones "Cancel" / "Logout".

#### [NEW] `fragment_logged_out.xml`
- Pantalla final con el mensaje "You have been logged out" y botón "Back to Login".

## Verification Plan

### Manual Verification
- Navegar por todo el flujo desde el Dashboard hasta la sumisión de una decisión.
- Verificar que el flujo de Logout muestre la confirmación y luego la pantalla de salida.
- Comprobar que los badges de prioridad (High, Medium, Low) tengan los colores correctos.
