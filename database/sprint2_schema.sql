-- =====================================================================
-- SPRINT 2 Y 3: SALUS LABORIS - SALUD OCUPACIONAL Y CERTIFICADOS
-- =====================================================================

-- 1. EMPRESA
CREATE TABLE IF NOT EXISTS empresa (
    id_empresa INT AUTO_INCREMENT NOT NULL,
    ruc VARCHAR(11) NOT NULL,
    razon_social VARCHAR(200) NOT NULL,
    direccion VARCHAR(250) NULL,
    correo VARCHAR(150) NULL,
    telefono VARCHAR(20) NULL,
    estado BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_empresa PRIMARY KEY (id_empresa),
    CONSTRAINT uq_empresa_ruc UNIQUE (ruc),
    CONSTRAINT fk_empresa_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_empresa_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 2. PUESTO DE TRABAJO
CREATE TABLE IF NOT EXISTS puesto_trabajo (
    id_puesto INT AUTO_INCREMENT NOT NULL,
    id_empresa INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(250) NULL,
    estado BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_puesto_trabajo PRIMARY KEY (id_puesto),
    CONSTRAINT fk_puesto_empresa FOREIGN KEY (id_empresa) REFERENCES empresa(id_empresa),
    CONSTRAINT fk_puesto_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_puesto_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 3. TRABAJADOR
CREATE TABLE IF NOT EXISTS trabajador (
    id_trabajador INT AUTO_INCREMENT NOT NULL,
    id_persona INT NOT NULL,
    id_empresa INT NOT NULL,
    id_puesto INT NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_trabajador PRIMARY KEY (id_trabajador),
    CONSTRAINT uq_trabajador_persona_empresa UNIQUE (id_persona, id_empresa),
    CONSTRAINT fk_trabajador_persona FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
    CONSTRAINT fk_trabajador_empresa FOREIGN KEY (id_empresa) REFERENCES empresa(id_empresa),
    CONSTRAINT fk_trabajador_puesto FOREIGN KEY (id_puesto) REFERENCES puesto_trabajo(id_puesto),
    CONSTRAINT fk_trabajador_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_trabajador_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 4. EXAMEN
CREATE TABLE IF NOT EXISTS examen (
    id_examen INT AUTO_INCREMENT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(250) NULL,
    estado BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_examen PRIMARY KEY (id_examen),
    CONSTRAINT uq_examen_nombre UNIQUE (nombre),
    CONSTRAINT fk_examen_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_examen_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 5. PROTOCOLO
CREATE TABLE IF NOT EXISTS protocolo (
    id_protocolo INT AUTO_INCREMENT NOT NULL,
    id_puesto INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(250) NULL,
    estado BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_protocolo PRIMARY KEY (id_protocolo),
    CONSTRAINT fk_protocolo_puesto FOREIGN KEY (id_puesto) REFERENCES puesto_trabajo(id_puesto),
    CONSTRAINT fk_protocolo_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_protocolo_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 6. PROTOCOLO_EXAMEN
CREATE TABLE IF NOT EXISTS protocolo_examen (
    id_protocolo_examen INT AUTO_INCREMENT NOT NULL,
    id_protocolo INT NOT NULL,
    id_examen INT NOT NULL,
    obligatorio BOOLEAN NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_protocolo_examen PRIMARY KEY (id_protocolo_examen),
    CONSTRAINT uq_protocolo_examen UNIQUE (id_protocolo, id_examen),
    CONSTRAINT fk_prot_ex_protocolo FOREIGN KEY (id_protocolo) REFERENCES protocolo(id_protocolo),
    CONSTRAINT fk_prot_ex_examen FOREIGN KEY (id_examen) REFERENCES examen(id_examen),
    CONSTRAINT fk_prot_ex_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_prot_ex_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 7. EVALUACION
CREATE TABLE IF NOT EXISTS evaluacion (
    id_evaluacion INT AUTO_INCREMENT NOT NULL,
    id_trabajador INT NOT NULL,
    id_protocolo INT NOT NULL,
    fecha_evaluacion DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, EN_PROCESO, OBSERVADO, FINALIZADO
    observacion VARCHAR(500) NULL,
    id_usuario_validador INT NULL,
    fecha_validacion DATETIME NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_evaluacion PRIMARY KEY (id_evaluacion),
    CONSTRAINT fk_evaluacion_trabajador FOREIGN KEY (id_trabajador) REFERENCES trabajador(id_trabajador),
    CONSTRAINT fk_evaluacion_protocolo FOREIGN KEY (id_protocolo) REFERENCES protocolo(id_protocolo),
    CONSTRAINT fk_evaluacion_validador FOREIGN KEY (id_usuario_validador) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_evaluacion_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_evaluacion_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 8. EVALUACION_EXAMEN
CREATE TABLE IF NOT EXISTS evaluacion_examen (
    id_evaluacion_examen INT AUTO_INCREMENT NOT NULL,
    id_evaluacion INT NOT NULL,
    id_examen INT NOT NULL,
    obligatorio BOOLEAN NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, COMPLETADO, OBSERVADO
    observacion VARCHAR(500) NULL,
    fecha_resultado DATETIME NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion INT NOT NULL,
    fecha_modificacion DATETIME NULL,
    usuario_modificacion INT NULL,
    CONSTRAINT pk_evaluacion_examen PRIMARY KEY (id_evaluacion_examen),
    CONSTRAINT uq_evaluacion_examen UNIQUE (id_evaluacion, id_examen),
    CONSTRAINT fk_eval_ex_evaluacion FOREIGN KEY (id_evaluacion) REFERENCES evaluacion(id_evaluacion),
    CONSTRAINT fk_eval_ex_examen FOREIGN KEY (id_examen) REFERENCES examen(id_examen),
    CONSTRAINT fk_eval_ex_usuario_creacion FOREIGN KEY (usuario_creacion) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_eval_ex_usuario_modificacion FOREIGN KEY (usuario_modificacion) REFERENCES usuario(id_usuario)
);

-- 9. CERTIFICADO (Sprint 3: Objetivo Central)
CREATE TABLE IF NOT EXISTS certificado (
    id_certificado INT AUTO_INCREMENT NOT NULL,
    id_evaluacion INT NOT NULL,
    codigo VARCHAR(50) NOT NULL,
    resultado_aptitud VARCHAR(50) NOT NULL DEFAULT 'APTO', -- APTO, APTO_CON_RESTRICCIONES, NO_APTO
    conclusiones VARCHAR(500) NULL,
    recomendaciones VARCHAR(500) NULL,
    restricciones VARCHAR(500) NULL,
    fecha_emision DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_vigencia_fin DATE NULL,
    id_medico_firmante INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'EMITIDO',
    CONSTRAINT pk_certificado PRIMARY KEY (id_certificado),
    CONSTRAINT uq_certificado_codigo UNIQUE (codigo),
    CONSTRAINT uq_certificado_evaluacion UNIQUE (id_evaluacion),
    CONSTRAINT fk_cert_evaluacion FOREIGN KEY (id_evaluacion) REFERENCES evaluacion(id_evaluacion),
    CONSTRAINT fk_cert_medico FOREIGN KEY (id_medico_firmante) REFERENCES usuario(id_usuario)
);

-- REGISTRAR NUEVAS PÁGINAS DEL SISTEMA EN LA TABLA pagina
INSERT IGNORE INTO pagina (id_pagina, nombre, ruta, icono, estado) VALUES
(5, 'Empresas', '/empresas', 'business', 1),
(6, 'Puestos de Trabajo', '/puestos', 'work', 1),
(7, 'Trabajadores', '/trabajadores', 'engineering', 1),
(8, 'Catálogo de Exámenes', '/examenes', 'biotech', 1),
(9, 'Protocolos Médicos', '/protocolos', 'rule', 1),
(10, 'Evaluaciones Médicas', '/evaluaciones', 'clinical_notes', 1),
(11, 'Certificados de Aptitud', '/certificados', 'verified', 1);

-- ASIGNAR ACCESOS A LOS ROLES ADMIN (id_rol = 1) Y MEDICO (id_rol = 2)
INSERT IGNORE INTO acceso (id_rol, id_pagina) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11),
(2, 1), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11);

-- DATOS INICIALES SEMILLA (SEED DATA)
-- 1. Exámenes base aprobados por MINSA
INSERT IGNORE INTO examen (id_examen, nombre, descripcion, estado, usuario_creacion) VALUES
(1, 'Medicina General', 'Examen físico general, signos vitales y antecedentes patológicos', 1, 1),
(2, 'Audiometría Ocupacional', 'Evaluación de capacidad auditiva en cabina insonorizada', 1, 1),
(3, 'Evaluación Oftalmológica', 'Agudeza visual, campimetría y test de colores', 1, 1),
(4, 'Espirometría', 'Evaluación de capacidad pulmonar y ventilatoria', 1, 1),
(5, 'Electrocardiograma (EKG)', 'Registro de actividad eléctrica del corazón en reposo', 1, 1),
(6, 'Hemograma y Perfil Lipídico', 'Análisis de laboratorio de sangre y bioquímica', 1, 1),
(7, 'Radiografía de Tórax OIT', 'Radiografía digital con lectura bajo normas OIT', 1, 1),
(8, 'Evaluación Psicológica Ocupacional', 'Test psicométrico y evaluación de aptitud laboral', 1, 1);

-- 2. Empresa de prueba
INSERT IGNORE INTO empresa (id_empresa, ruc, razon_social, direccion, correo, telefono, estado, usuario_creacion) VALUES
(1, '20123456789', 'Constructora Andina SAC', 'Av. Javier Prado Este 2450, San Borja, Lima', 'contacto@constructoraandina.com', '987654321', 1, 1),
(2, '20556677881', 'Minera del Centro Perú S.A.', 'Av. República de Panamá 3560, San Isidro, Lima', 'sst@mineradelcentro.com.pe', '998877665', 1, 1);

-- 3. Puestos de trabajo
INSERT IGNORE INTO puesto_trabajo (id_puesto, id_empresa, nombre, descripcion, estado, usuario_creacion) VALUES
(1, 1, 'Operador de Maquinaria Pesada', 'Operación de retroexcavadoras y volquetes en obra', 1, 1),
(2, 1, 'Prevencionista de Riesgos (SST)', 'Supervisión de seguridad y normativas en campo', 1, 1),
(3, 2, 'Técnico de Mantenimiento Mina', 'Mantenimiento preventivo en interior de mina', 1, 1);

-- 4. Protocolo médico por puesto
INSERT IGNORE INTO protocolo (id_protocolo, id_puesto, nombre, descripcion, estado, usuario_creacion) VALUES
(1, 1, 'Protocolo Ocupacional para Operadores', 'Protocolo obligatorio para trabajos con ruido y maquinaria pesada', 1, 1),
(2, 2, 'Protocolo Administrativo y Supervisión', 'Protocolo estándar de supervisión de campo', 1, 1);

-- 5. Exámenes asignados al protocolo 1
INSERT IGNORE INTO protocolo_examen (id_protocolo, id_examen, obligatorio, usuario_creacion) VALUES
(1, 1, 1, 1), -- Medicina General (Obligatorio)
(1, 2, 1, 1), -- Audiometría (Obligatorio)
(1, 3, 1, 1), -- Oftalmología (Obligatorio)
(1, 4, 0, 1), -- Espirometría (Opcional)
(1, 5, 1, 1); -- EKG (Obligatorio)

-- 6. Trabajadores vinculados
INSERT IGNORE INTO trabajador (id_trabajador, id_persona, id_empresa, id_puesto, estado, usuario_creacion) VALUES
(1, 1, 1, 1, 1, 1),
(2, 2, 1, 2, 1, 1);

-- 7. Evaluación de ejemplo
INSERT IGNORE INTO evaluacion (id_evaluacion, id_trabajador, id_protocolo, fecha_evaluacion, estado, observacion, id_usuario_validador, fecha_validacion, usuario_creacion) VALUES
(1, 1, 1, '2026-10-23', 'FINALIZADO', 'Evaluación médica completada sin observaciones de riesgo.', 1, '2026-10-23 15:30:00', 1);

-- 8. Exámenes de la evaluación 1
INSERT IGNORE INTO evaluacion_examen (id_evaluacion, id_examen, obligatorio, estado, observacion, fecha_resultado, usuario_creacion) VALUES
(1, 1, 1, 'COMPLETADO', 'Presión arterial y signos dentro de límites normales.', '2026-10-23 10:00:00', 1),
(1, 2, 1, 'COMPLETADO', 'Audición bilateral conservada sin hipoacusia.', '2026-10-23 11:30:00', 1),
(1, 3, 1, 'COMPLETADO', 'Visión 20/20 con correctores normales.', '2026-10-23 12:00:00', 1),
(1, 5, 1, 'COMPLETADO', 'Trazo sinusal normal sin arritmias.', '2026-10-23 14:00:00', 1);

-- 9. Certificado emitido para la evaluación 1
INSERT IGNORE INTO certificado (id_certificado, id_evaluacion, codigo, resultado_aptitud, conclusiones, recomendaciones, restricciones, fecha_emision, fecha_vigencia_fin, id_medico_firmante, estado) VALUES
(1, 1, 'CERT-2026-0001', 'APTO', 'Trabajador cumple con el perfil médico ocupacional para el puesto.', 'Uso obligatorio de EPP auditivo y pausas activas.', 'Ninguna.', '2026-10-23 16:00:00', '2027-10-23', 1, 'EMITIDO');
