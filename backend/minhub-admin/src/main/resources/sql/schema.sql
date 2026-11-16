-- Keeper 节点及其当前连接凭据
CREATE TABLE IF NOT EXISTS SYS_KEEPER (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    credential_id VARCHAR(64) UNIQUE,
    credential_hash VARBINARY(32),
    create_time TIMESTAMP WITH TIME ZONE NOT NULL,
    update_time TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_keeper_credential_pair CHECK (
        (credential_id IS NULL AND credential_hash IS NULL)
        OR (credential_id IS NOT NULL AND credential_hash IS NOT NULL)
    )
);
