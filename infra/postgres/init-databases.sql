-- ============================================================================
-- FoodExpress PostgreSQL 16 initialization: one database per microservice
-- No shared tables across services (Section 3 constraint).
-- ============================================================================
CREATE DATABASE core_db;
CREATE DATABASE courier_db;
CREATE DATABASE support_db;
CREATE DATABASE payment_db;
CREATE DATABASE keycloak_db;
