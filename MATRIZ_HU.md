Resultado por historia
HU	Estado	 código
01	Cumple	Valida título, categoría, fecha, horas y cupo mínimo 1. El evento queda en BORRADOR (201). La ubicación es opcional.
02	Cumple	Bloquea la edición de eventos cancelados o finalizados. El cupo no puede quedar por debajo de los inscritos. Un organizador ajeno recibe 403.
03	Cumple	Publicar, cerrar y reabrir tienen transiciones validadas.
04	Cumple	El motivo es obligatorio (máximo 500 caracteres). Se guardan quién canceló, cuándo y por qué, y queda en la auditoría.
05	Cumple	/api/catalogo es público y solo lista eventos PUBLICADOS, ordenados por fecha.
06	Cumple	Filtra por categoría, modalidad y fecha exacta, y además por texto.
07	Cumple	Registro con clave de mínimo 8 caracteres. Un correo repetido da 409. El login usa BCrypt.
08	Parcial	Las tarjetas muestran horario, lugar, modalidad y cupos, pero no hay página de detalle.
09	Cumple	Exige evento PUBLICADO y que no haya iniciado.
10	Cumple	Hay restricción única (evento, usuario), bloqueo pesimista de la fila del evento y control de cupo (409).
11	Parcial	La cancelación libera el cupo, pero no existe ningún plazo permitido.
12	Cumple	/mias lista activas y canceladas.
13	Cumple	Solo el dueño del evento o un administrador puede verla (403 si no).
14	Cumple	Marca Asistió o No asistió. Un evento futuro da 409 y queda en la auditoría.
15	Cumple	Por evento: cupo, inscritos, libres, % de ocupación y asistencia.
16	Cumple	Solo el administrador la ve (403 si no). Muestra las últimas 200 operaciones.