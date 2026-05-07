-- ============================================================
-- Script de datos iniciales para el perfil de desarrollo (dev)
-- Crea roles y permisos base para poder probar la aplicación localmente.
-- Se ejecuta automáticamente al arrancar con spring.sql.init.mode=always
-- ============================================================

-- Permisos granulares del sistema
INSERT INTO permissions (id, name, description) VALUES ('perm-001', 'CREATE_USER', 'Permite crear nuevos usuarios en el sistema') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-002', 'VIEW_USERS', 'Permite ver la lista de usuarios') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-003', 'DELETE_USER', 'Permite eliminar usuarios del sistema') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-004', 'VIEW_ACCOUNTS', 'Permite ver cuentas bancarias') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-005', 'MAKE_TRANSFER', 'Permite realizar transferencias bancarias') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-006', 'VIEW_TRANSACTIONS', 'Permite ver historial de transacciones') ON CONFLICT (name) DO NOTHING;
INSERT INTO permissions (id, name, description) VALUES ('perm-007', 'MANAGE_ROLES', 'Permite gestionar roles y permisos') ON CONFLICT (name) DO NOTHING;

-- Roles del sistema
INSERT INTO roles (id, name, description) VALUES ('role-001', 'USER', 'Usuario básico del banco - puede ver cuentas y hacer transferencias') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (id, name, description) VALUES ('role-002', 'ADMIN', 'Administrador - puede gestionar usuarios') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (id, name, description) VALUES ('role-003', 'SUPER_ADMIN', 'Super administrador - acceso total al sistema') ON CONFLICT (name) DO NOTHING;

-- Asignación de permisos a roles (tabla intermedia role_permissions)
-- USER: ver cuentas, hacer transferencias, ver transacciones
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-001', 'role-001', 'perm-004') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-002', 'role-001', 'perm-005') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-003', 'role-001', 'perm-006') ON CONFLICT (role_id, permission_id) DO NOTHING;

-- ADMIN: todo lo de USER + crear/ver/eliminar usuarios
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-004', 'role-002', 'perm-001') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-005', 'role-002', 'perm-002') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-006', 'role-002', 'perm-003') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-007', 'role-002', 'perm-004') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-008', 'role-002', 'perm-005') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-009', 'role-002', 'perm-006') ON CONFLICT (role_id, permission_id) DO NOTHING;

-- SUPER_ADMIN: todos los permisos
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-010', 'role-003', 'perm-001') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-011', 'role-003', 'perm-002') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-012', 'role-003', 'perm-003') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-013', 'role-003', 'perm-004') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-014', 'role-003', 'perm-005') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-015', 'role-003', 'perm-006') ON CONFLICT (role_id, permission_id) DO NOTHING;
INSERT INTO role_permissions (id, role_id, permission_id) VALUES ('rp-016', 'role-003', 'perm-007') ON CONFLICT (role_id, permission_id) DO NOTHING;

-- USUARIO SUPER_ADMIN DE PRUEBA
INSERT INTO user_security (id, username, password) VALUES ('user-001', 'SUPER_ADMIN', '$2b$12$fo27PQSU.eathgtCMWX2ZuETMc0DecMMd8jBUm2qpB1/yJLTVTLh6') ON CONFLICT (username) DO NOTHING; -- Contraseña: "SUPER_ADMIN" (bcrypt)
INSERT INTO user_roles (id, user_id, role_id) VALUES ('ur-001', 'user-001', 'role-003') ON CONFLICT (user_id, role_id) DO NOTHING; -- Asignar rol SUPER_ADMIN al usuario de prueba
