drop table if exists vacaciones;
drop table if exists usuario;
drop table if exists labor_jardineria;
drop table if exists reserva;
drop table if exists partido;
drop table if exists entrenamiento;
drop table if exists equipo;
drop table if exists instalacion;
drop table if exists horario_especifico;
drop table if exists horario;
drop table if exists empleado;
create table empleado (
    id integer primary key autoincrement,
    nombre varchar(50) not null,
    apellido varchar(50) not null,
    dni varchar(9) not null unique,
    telefono varchar(15) not null,
    fechaNacimiento date not null,
    tipo varchar(15) not null
                      check (tipo in ('DEPORTIVO', 'NO_DEPORTIVO')),
    posicion varchar(40) not null,
    salarioAnual decimal(10,2) not null
                      check (salarioAnual > 0)
);

--Turnos del horario semanal por defecto de los empleados no deportivos.
--Las horas son minutos desde las 00:00 (0..1440); diaSemana: 1=lunes ... 7=domingo
create table horario (
    id integer primary key autoincrement,
    empleadoId integer not null references empleado(id),
    diaSemana integer not null check (diaSemana between 1 and 7),
    horaInicio integer not null,
    horaFin integer not null,
    check (horaInicio >= 0 and horaFin <= 1440 and horaInicio < horaFin)
);

--Turnos de un horario de dia especifico (HU 35204): sobrescriben en su totalidad el horario periodico de esa fecha.
create table horario_especifico (
    id integer primary key autoincrement,
    empleadoId integer not null references empleado(id),
    fecha date not null,
    horaInicio integer not null,
    horaFin integer not null,
    check (horaInicio >= 0 and horaFin <= 1440 and horaInicio < horaFin)
);

create table instalacion (
    id integer primary key autoincrement,
    nombre varchar(50) not null unique
);

--Cada equipo tiene un entrenador (empleado) y un entrenador solo entrena a un equipo. Solo el entrenador de un
--equipo (o el gerente) asigna sus entrenamientos. Es null si el equipo se queda sin entrenador (HU 36124)
create table equipo (
    id integer primary key autoincrement,
    nombre varchar(50) not null unique,
    entrenadorId integer unique references empleado(id)
);

--Usos de las instalaciones por los equipos de la entidad (HU 35206 y 36124). Tras acabar cualquiera
--de ellos no se admiten reservas de usuarios externos en esa instalacion hasta pasada hora y media
create table entrenamiento (
    id integer primary key autoincrement,
    equipoId integer not null references equipo(id),
    instalacionId integer not null references instalacion(id),
    fecha date not null,
    horaInicio integer not null,
    horaFin integer not null,
    check (horaInicio >= 0 and horaFin <= 1440 and horaInicio < horaFin)
);

create table partido (
    id integer primary key autoincrement,
    equipoId integer not null references equipo(id),
    instalacionId integer not null references instalacion(id),
    fecha date not null,
    horaInicio integer not null,
    horaFin integer not null,
    check (horaInicio >= 0 and horaFin <= 1440 and horaInicio < horaFin)
);

--Reservas de usuarios externos (HU 35206): entre las 8:00 y las 22:00, de al menos 1 hora, a 50 euros la hora
create table reserva (
    id integer primary key autoincrement,
    instalacionId integer not null references instalacion(id),
    fecha date not null,
    horaInicio integer not null,
    horaFin integer not null,
    nombreUsuario varchar(100) not null,
    numeroTarjeta varchar(19) not null,
    importe decimal(10,2) not null
                      check (importe > 0),
    check (horaInicio >= 480 and horaFin <= 1320 and horaFin - horaInicio >= 60)
);

--Labores de jardineria programadas en las instalaciones (HU 36125). Los entrenamientos tienen prioridad sobre
--ellas: al asignar un entrenamiento que coincide con una labor, aunque sea en parte, la labor se elimina (HU 36124)
create table labor_jardineria (
    id integer primary key autoincrement,
    instalacionId integer not null references instalacion(id),
    empleadoId integer not null references empleado(id),
    descripcion varchar(200) not null,
    fecha date not null,
    horaInicio integer not null,
    horaFin integer not null,
    check (horaInicio >= 0 and horaFin <= 1440 and horaInicio < horaFin)
);

--Cuentas de acceso de los empleados (HU 37116). El rol de una cuenta es la posicion del empleado al que pertenece;
--Un empleado tiene como mucho una cuenta
create table usuario (
    id integer primary key autoincrement,
    nombreUsuario varchar(30) not null unique
                      check (length(nombreUsuario) > 0),
    contrasena varchar(64) not null
                      check (length(contrasena) > 0),
    empleadoId integer not null unique references empleado(id)
);

--Periodos de vacaciones de los empleados no deportivos (HU 37118), con la fecha de inicio y la de fin incluidas.
--Los registra el propio empleado; no pueden empezar antes de hoy, solaparse entre si ni sumar mas de 22 dias al año
create table vacaciones (
    id integer primary key autoincrement,
    empleadoId integer not null references empleado(id),
    fechaInicio date not null,
    fechaFin date not null,
    check (fechaInicio <= fechaFin)
);
