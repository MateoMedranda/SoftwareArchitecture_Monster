/*==============================================================*/
/* EUREKABANK - 01. MODELO (SERVIDOR REST + PAGOS QR)           */
/* Base de datos: eurekabank_db                                 */
/* Motor: MySQL 8.0 (contenedor local)                          */
/*                                                              */
/* Esquema utilizado por el servidor Java actual:               */
/*   ROL, SUCURSAL, USUARIO, CUENTA, PERTENECE, TOKEN,          */
/*   TRANSACCION                                                 */
/*                                                              */
/* Ampliacion de pagos QR:                                       */
/*   ESTABLECIMIENTO, CODIGO_QR, PAGO                            */
/*==============================================================*/

create database if not exists eurekabank_db
   default character set utf8mb4
   collate utf8mb4_unicode_ci;

use eurekabank_db;

set foreign_key_checks = 0;

drop table if exists PAGO;
drop table if exists CODIGO_QR;
drop table if exists ESTABLECIMIENTO;
drop table if exists PERTENECE;
drop table if exists TRANSACCION;
drop table if exists TOKEN;
drop table if exists CUENTA;
drop table if exists USUARIO;
drop table if exists SUCURSAL;
drop table if exists ROL;

set foreign_key_checks = 1;

/*==============================================================*/
/* Table: ROL                                                   */
/*==============================================================*/
create table ROL
(
   ROL_ID               varchar(36) not null,
   ROL_NOMBRE           varchar(36) not null,
   primary key (ROL_ID),
   unique key UK_ROL_NOMBRE (ROL_NOMBRE)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: SUCURSAL                                              */
/*==============================================================*/
create table SUCURSAL
(
   SUCURSAL_ID          varchar(36) not null,
   SUCURSAL_NOMBRE      varchar(64) not null,
   primary key (SUCURSAL_ID)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: USUARIO                                               */
/*==============================================================*/
create table USUARIO
(
   USUARIO_ID           varchar(36) not null,
   ROL_ID               varchar(36),
   USUARIO_NOMBRE       varchar(36) not null,
   USUARIO_APELLIDO     varchar(36) not null,
   USUARIO_TELEFONO     varchar(36) not null,
   USUARIO_USUARIO      varchar(36) not null,
   USUARIO_CONTRASEANIA varchar(64) not null,
   primary key (USUARIO_ID),
   unique key UK_USUARIO_USUARIO (USUARIO_USUARIO)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: CUENTA                                                */
/*==============================================================*/
create table CUENTA
(
   CUENTA_ID            varchar(36) not null,
   CUENTA_NUMERO        varchar(10) not null,
   SUCURSAL_ID          varchar(36),
   CUENTA_SALDO         decimal(15,2) not null,
   CUENTA_ESTADO        varchar(24) not null,
   primary key (CUENTA_ID),
   unique key UK_CUENTA_NUMERO (CUENTA_NUMERO)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: PERTENECE                                             */
/*==============================================================*/
create table PERTENECE
(
   CUENTA_ID            varchar(36) not null,
   USUARIO_ID           varchar(36) not null,
   primary key (CUENTA_ID, USUARIO_ID)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: TOKEN                                                 */
/*==============================================================*/
create table TOKEN
(
   TOKEN_ID             varchar(36) not null,
   TOKEN_TOKEN          varchar(124) not null,
   TOKEN_ESTADO         varchar(24) not null,
   USUARIO_ID           varchar(36) not null,
   TOKEN_CREADO_EN      datetime not null default current_timestamp,
   primary key (TOKEN_ID)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: TRANSACCION                                           */
/*==============================================================*/
create table TRANSACCION
(
   TRANSACCION_ID       varchar(36) not null,
   CUENTA_ID            varchar(36) not null,
   TRANSACCION_SALDO    decimal(15,2) not null,
   TRANSACCION_TIPO     varchar(48) not null,
   TRANSACCION_SALDO_ANTERIOR decimal(15,2) not null,
   TRANSACCION_SALDO_POSTERIOR decimal(15,2) not null,
   TRANSACCION_CREADO_EN datetime not null,
   TRANSACCION_CREADO_POR varchar(36) not null,
   primary key (TRANSACCION_ID)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: ESTABLECIMIENTO                                       */
/*==============================================================*/
create table ESTABLECIMIENTO
(
   ESTABLECIMIENTO_ID   varchar(36) not null,
   ESTABLECIMIENTO_NOMBRE varchar(120) not null,
   ESTABLECIMIENTO_RUC  varchar(20) not null,
   ESTABLECIMIENTO_DIRECCION varchar(200),
   ESTABLECIMIENTO_TELEFONO varchar(20),
   ESTABLECIMIENTO_CORREO varchar(120),
   CUENTA_ID            varchar(36) not null,
   ESTABLECIMIENTO_ESTADO varchar(20) not null default 'ACTIVO',
   ESTABLECIMIENTO_CREADO_EN timestamp not null default current_timestamp,
   primary key (ESTABLECIMIENTO_ID),
   unique key UK_ESTABLECIMIENTO_RUC (ESTABLECIMIENTO_RUC),
   unique key UK_ESTABLECIMIENTO_CUENTA (CUENTA_ID)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: CODIGO_QR                                             */
/*==============================================================*/
create table CODIGO_QR
(
   QR_ID                varchar(36) not null,
   ESTABLECIMIENTO_ID   varchar(36) not null,
   QR_TOKEN             char(36) not null,
   QR_ESTADO            varchar(20) not null default 'ACTIVO',
   QR_CREADO_EN         timestamp not null default current_timestamp,
   QR_EXPIRA_EN         datetime null,
   primary key (QR_ID),
   unique key UK_QR_TOKEN (QR_TOKEN)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Table: PAGO                                                  */
/*==============================================================*/
create table PAGO
(
   PAGO_ID              varchar(36) not null,
   PAGO_REFERENCIA      varchar(50) not null,
   USUARIO_ID           varchar(36) not null,
   CUENTA_ORIGEN_ID     varchar(36) not null,
   ESTABLECIMIENTO_ID   varchar(36) not null,
   QR_ID                varchar(36) not null,
   PAGO_IMPORTE         decimal(15,2) not null,
   PAGO_MONEDA          char(3) not null default 'USD',
   PAGO_ESTADO          varchar(20) not null default 'CONFIRMADO',
   PAGO_CLAVE_IDEMPOTENCIA varchar(64) not null,
   PAGO_FECHA_PAGO      datetime null,
   PAGO_CREADO_EN       timestamp not null default current_timestamp,
   primary key (PAGO_ID),
   unique key UK_PAGO_REFERENCIA (PAGO_REFERENCIA),
   unique key UK_PAGO_IDEMPOTENCIA (PAGO_CLAVE_IDEMPOTENCIA),
   constraint CHK_PAGO_IMPORTE check (PAGO_IMPORTE > 0)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

/*==============================================================*/
/* Foreign keys                                                 */
/*==============================================================*/
alter table USUARIO add constraint FK_USUARIO_ROL foreign key (ROL_ID)
      references ROL (ROL_ID) on delete restrict on update restrict;

alter table CUENTA add constraint FK_CUENTA_SUCURSAL foreign key (SUCURSAL_ID)
      references SUCURSAL (SUCURSAL_ID) on delete restrict on update restrict;

alter table PERTENECE add constraint FK_PERTENECE_CUENTA foreign key (CUENTA_ID)
      references CUENTA (CUENTA_ID) on delete restrict on update restrict;

alter table PERTENECE add constraint FK_PERTENECE_USUARIO foreign key (USUARIO_ID)
      references USUARIO (USUARIO_ID) on delete restrict on update restrict;

alter table TOKEN add constraint FK_TOKEN_USUARIO foreign key (USUARIO_ID)
      references USUARIO (USUARIO_ID) on delete restrict on update restrict;

alter table TRANSACCION add constraint FK_TRANSACCION_CUENTA foreign key (CUENTA_ID)
      references CUENTA (CUENTA_ID) on delete restrict on update restrict;

alter table ESTABLECIMIENTO add constraint FK_ESTABLECIMIENTO_CUENTA foreign key (CUENTA_ID)
      references CUENTA (CUENTA_ID) on delete restrict on update restrict;

alter table CODIGO_QR add constraint FK_QR_ESTABLECIMIENTO foreign key (ESTABLECIMIENTO_ID)
      references ESTABLECIMIENTO (ESTABLECIMIENTO_ID) on delete restrict on update restrict;

alter table PAGO add constraint FK_PAGO_USUARIO foreign key (USUARIO_ID)
      references USUARIO (USUARIO_ID) on delete restrict on update restrict;

alter table PAGO add constraint FK_PAGO_CUENTA foreign key (CUENTA_ORIGEN_ID)
      references CUENTA (CUENTA_ID) on delete restrict on update restrict;

alter table PAGO add constraint FK_PAGO_ESTABLECIMIENTO foreign key (ESTABLECIMIENTO_ID)
      references ESTABLECIMIENTO (ESTABLECIMIENTO_ID) on delete restrict on update restrict;

alter table PAGO add constraint FK_PAGO_QR foreign key (QR_ID)
      references CODIGO_QR (QR_ID) on delete restrict on update restrict;
