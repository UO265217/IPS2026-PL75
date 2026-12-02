--Datos para carga inicial de la base de datos (pruebas)
delete from vacaciones;
delete from usuario;
delete from labor_jardineria;
delete from reserva;
delete from partido;
delete from entrenamiento;
delete from equipo;
delete from instalacion;
delete from horario_especifico;
delete from horario;
delete from empleado;
insert into empleado(nombre, apellido, dni, telefono, fechaNacimiento, tipo, posicion, salarioAnual) values
    ('Ana', 'García', '11111111H', '600111111', '1980-05-20', 'NO_DEPORTIVO', 'GERENTE', 60000),
    ('Luis', 'Pérez', '22222222J', '600222222', '1995-03-14', 'DEPORTIVO', 'JUGADOR', 120000),
    ('Marta', 'López', '33333333P', '600333333', '1978-11-02', 'DEPORTIVO', 'ENTRENADOR', 80000),
    ('Hugo', 'Fernández', '44444444A', '600444444', '2010-07-30', 'DEPORTIVO', 'JUGADOR', 15000.50),
    ('Carlos', 'Ruiz', '66666666Z', '600666666', '1988-02-10', 'NO_DEPORTIVO', 'VENDEDOR_ENTRADAS', 24000),
    ('Lucía', 'Gómez', '77777777B', '600777777', '1992-09-25', 'NO_DEPORTIVO', 'ENCARGADO_TIENDA', 28000),
    ('Pedro', 'Sanz', '88888888Y', '600888888', '1975-12-01', 'NO_DEPORTIVO', 'JARDINERIA', 21000),
    ('Sara', 'Vidal', '99999999R', '600999999', '1985-06-18', 'NO_DEPORTIVO', 'DIRECTOR_COMUNICACIONES', 45000),
    ('Marcos', 'Díaz', '23456789D', '600123456', '1990-04-12', 'NO_DEPORTIVO', 'JARDINERIA', 21000),
    ('Raúl', 'Mora', '13572468F', '600121212', '1982-01-25', 'DEPORTIVO', 'ENTRENADOR', 70000);

--Horarios de ejemplo (minutos desde las 00:00; dia 1=lunes ... 7=domingo)
--Ana (gerente): lunes a viernes de 9:00 a 14:00 y los lunes tambien de 16:00 a 18:00 (27 h)
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 540, 840 from empleado, (select 1 as dia union select 2 union select 3 union select 4 union select 5)
    where dni = '11111111H';
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, 1, 960, 1080 from empleado where dni = '11111111H';

--Carlos (vendedor de entradas): turno partido de lunes a viernes, 9:00-13:00 y 16:00-20:00 (40 h, el limite)
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 540, 780 from empleado, (select 1 as dia union select 2 union select 3 union select 4 union select 5)
    where dni = '66666666Z';
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 960, 1200 from empleado, (select 1 as dia union select 2 union select 3 union select 4 union select 5)
    where dni = '66666666Z';

--Lucia (encargada de tienda): jueves a sabado 10:00-14:00 y 17:00-21:00, domingo 10:00-14:00 (28 h)
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 600, 840 from empleado, (select 4 as dia union select 5 union select 6 union select 7)
    where dni = '77777777B';
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 1020, 1260 from empleado, (select 4 as dia union select 5 union select 6)
    where dni = '77777777B';

--Pedro (jardineria): de lunes a sabado, de 7:00 a 13:00 (36 h)
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 420, 780 from empleado,
        (select 1 as dia union select 2 union select 3 union select 4 union select 5 union select 6)
    where dni = '88888888Y';

--Marcos (jardineria): de lunes a viernes, de 12:00 a 20:00 (40 h), para que haya mas de un jardinero (HU 36125)
insert into horario(empleadoId, diaSemana, horaInicio, horaFin)
    select id, dia, 720, 1200 from empleado, (select 1 as dia union select 2 union select 3 union select 4 union select 5)
    where dni = '23456789D';

--Sara (director de comunicaciones): sin horario, para ver una lista vacia

--Horarios de dia especifico de ejemplo (HU 35204). Cumplen sus reglas: el empleado tiene horario
--periodico y no se superan 8 h diarias ni 40 h semanales contando la semana con el dia ya sustituido
--Semana del 19 al 25 de octubre de 2026:
--Ana: el martes 20 trabaja de 10:00 a 18:00 en vez de 9:00 a 14:00 (la semana pasa de 27 h a 30 h)
insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)
    select id, '2026-10-20', 600, 1080 from empleado where dni = '11111111H';
--Carlos: el miercoles 21 un unico turno de 8:00 a 16:00 en vez del turno partido (sigue en 40 h)
insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)
    select id, '2026-10-21', 480, 960 from empleado where dni = '66666666Z';
--Pedro: el domingo 25, que no trabaja en su horario periodico, de 8:00 a 12:00 (llega justo a 40 h)
insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)
    select id, '2026-10-25', 480, 720 from empleado where dni = '88888888Y';
--Semana del 26 de octubre al 1 de noviembre de 2026:
--Lucia: el jueves 29 dos turnos, 9:00-12:00 y 13:00-15:00, en vez de 10:00-14:00 y 17:00-21:00 (pasa de 28 h a 25 h)
insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)
    select id, '2026-10-29', 540, 720 from empleado where dni = '77777777B';
insert into horario_especifico(empleadoId, fecha, horaInicio, horaFin)
    select id, '2026-10-29', 780, 900 from empleado where dni = '77777777B';

--Instalaciones, equipos y usos de las instalaciones por los equipos (HU 35206)
insert into instalacion(nombre) values ('Estadio'), ('Campo de entrenamiento 1'), ('Pabellón');
--Cada equipo con su entrenador: Marta entrena al primer equipo y Raul al juvenil
insert into equipo(nombre, entrenadorId)
    select 'Primer equipo', id from empleado where dni = '33333333P';
insert into equipo(nombre, entrenadorId)
    select 'Juvenil A', id from empleado where dni = '13572468F';

--Campo de entrenamiento 1, lunes 2 de noviembre de 2026: entrenamiento del juvenil de 10:00 a 12:00 (no se
--puede reservar hasta las 13:30) y una reserva externa de 18:00 a 19:30. Quedan libres 8:00-10:00, 13:30-18:00
--y 19:30-22:00. El martes 3 esta libre todo el dia
insert into entrenamiento(equipoId, instalacionId, fecha, horaInicio, horaFin)
    select e.id, i.id, '2026-11-02', 600, 720 from equipo e, instalacion i
    where e.nombre = 'Juvenil A' and i.nombre = 'Campo de entrenamiento 1';
insert into reserva(instalacionId, fecha, horaInicio, horaFin, nombreUsuario, numeroTarjeta, importe)
    select id, '2026-11-02', 1080, 1170, 'Club de pádel Oviedo', '4111111111111111', 75 from instalacion
    where nombre = 'Campo de entrenamiento 1';
--Miercoles 4: entrenamiento de 7:00 a 9:00, antes de abrir a usuarios externos; libre desde las 10:30
insert into entrenamiento(equipoId, instalacionId, fecha, horaInicio, horaFin)
    select e.id, i.id, '2026-11-04', 420, 540 from equipo e, instalacion i
    where e.nombre = 'Primer equipo' and i.nombre = 'Campo de entrenamiento 1';
--Jueves 5: entrenamientos de 8:00 a 9:00 y de 11:15 a 12:00; el hueco de 10:30 a 11:15 dura menos de 1 hora
--y no cuenta como franja libre, que es de 13:30 a 22:00
insert into entrenamiento(equipoId, instalacionId, fecha, horaInicio, horaFin)
    select e.id, i.id, '2026-11-05', 480, 540 from equipo e, instalacion i
    where e.nombre = 'Juvenil A' and i.nombre = 'Campo de entrenamiento 1';
insert into entrenamiento(equipoId, instalacionId, fecha, horaInicio, horaFin)
    select e.id, i.id, '2026-11-05', 675, 720 from equipo e, instalacion i
    where e.nombre = 'Juvenil A' and i.nombre = 'Campo de entrenamiento 1';

--Estadio, domingo 8 de noviembre de 2026: partido del primer equipo de 17:00 a 19:00; libres 8:00-17:00 y 20:30-22:00
insert into partido(equipoId, instalacionId, fecha, horaInicio, horaFin)
    select e.id, i.id, '2026-11-08', 1020, 1140 from equipo e, instalacion i
    where e.nombre = 'Primer equipo' and i.nombre = 'Estadio';

--Labores de jardineria de ejemplo (HU 36125 y 36124): Pedro trabaja de lunes a sabado de 7:00 a 13:00
--Campo de entrenamiento 1, lunes 2 de noviembre de 2026: cortar el cesped de 8:00 a 9:00
insert into labor_jardineria(instalacionId, empleadoId, descripcion, fecha, horaInicio, horaFin)
    select i.id, e.id, 'Cortar el césped', '2026-11-02', 480, 540 from instalacion i, empleado e
    where i.nombre = 'Campo de entrenamiento 1' and e.dni = '88888888Y';
--Estadio, lunes 2 de noviembre de 2026: abonar el cesped de 9:00 a 10:00 (Pedro tiene labores en dos instalaciones)
insert into labor_jardineria(instalacionId, empleadoId, descripcion, fecha, horaInicio, horaFin)
    select i.id, e.id, 'Abonar el césped', '2026-11-02', 540, 600 from instalacion i, empleado e
    where i.nombre = 'Estadio' and e.dni = '88888888Y';
--Estadio, martes 3 de noviembre de 2026: revisar el riego de 9:00 a 11:00
insert into labor_jardineria(instalacionId, empleadoId, descripcion, fecha, horaInicio, horaFin)
    select i.id, e.id, 'Revisar el riego', '2026-11-03', 540, 660 from instalacion i, empleado e
    where i.nombre = 'Estadio' and e.dni = '88888888Y';

--Cuentas de ejemplo (HU 37116): una por empleado salvo los de abajo; contrasena (se guarda su SHA-256) = nombre de usuario + 123
--Sara (director de comunicaciones) y los jugadores Luis y Hugo no tienen cuenta
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'ana', 'e82827b00b2ca8620beb37f879778c082b292a52270390cff35b6fe3157f4e8b', id from empleado where dni = '11111111H';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'marta', '1012b10a6172a9e0c9cf0f81db785db1abc7cdd2eecb4a45b03442c7beb8b719', id from empleado where dni = '33333333P';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'carlos', 'ac9c2c34c9f7ad52528c3422af40a66e2e24aaf2a727831255413c9470158984', id from empleado where dni = '66666666Z';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'lucia', '5e96a6cf706c46feaeda94715b59ffa61c09f2d46c122ce7456f385de6c51a06', id from empleado where dni = '77777777B';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'pedro', '2702cb34ee041711b9df0c67a8d5c9de02110c80e3fc966ba8341456dbc9ef2b', id from empleado where dni = '88888888Y';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'marcos', 'd52d73c7f98eaf8689eb9203765ff63c991ae2948d84ca348ab5d986ebeb6ff6', id from empleado where dni = '23456789D';
insert into usuario(nombreUsuario, contrasena, empleadoId)
    select 'raul', '16f04c3e2876cf0054398f1093f0e6913ecb5064cb60ae6bee899c0e16f46418', id from empleado where dni = '13572468F';

--Vacaciones de ejemplo (HU 37118): Pedro lleva 14 de sus 22 dias (del 3 al 9 de agosto y del 21 al 27 de diciembre)
insert into vacaciones(empleadoId, fechaInicio, fechaFin)
    select id, '2026-08-03', '2026-08-09' from empleado where dni = '88888888Y';
insert into vacaciones(empleadoId, fechaInicio, fechaFin)
    select id, '2026-12-21', '2026-12-27' from empleado where dni = '88888888Y';
