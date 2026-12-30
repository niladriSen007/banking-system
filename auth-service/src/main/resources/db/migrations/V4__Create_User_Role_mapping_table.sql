CREATE SCHEMA IF NOT EXISTS banking;

CREATE TABLE banking.user_roles{
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    -- Why composite primary key ?
    --> Because we do not want to assign same role to the user more than once 
    CONSTRAINT pk_user_roles(user_id,role_id),

    -- Why two foreign keys relationship here?
    --> Because we do not want to assign invalid user/invaid roles to each entity
    CONSTRAINT fk_user_roles_user FOREIGN KEY(user_id) REFERENCES banking.users(id) ON DELETE CASCADE;
    CONSTRAINT fk_user_roles_role FOREIGN KEY(role_id) REFERENCES banking.ROLES(id);
}