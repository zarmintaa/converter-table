--liquibase formatted sql

--changeset dev:002-1
CREATE TABLE dbo.import_session
(
    session_id   VARCHAR(50)  NOT NULL,
    table_code   VARCHAR(36)  NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    total_rows   INT          NOT NULL DEFAULT 0,
    valid_rows   INT          NOT NULL DEFAULT 0,
    invalid_rows INT          NOT NULL DEFAULT 0,
    is_valid     BIT          NOT NULL DEFAULT 0,
    created_at   DATETIME     NOT NULL DEFAULT GETDATE(),
    expired_at   DATETIME     NOT NULL,
    CONSTRAINT pk_import_session PRIMARY KEY (session_id),
    CONSTRAINT fk_import_session_table FOREIGN KEY (table_code)
        REFERENCES dbo.import_table_config (code)
);

--changeset dev:002-2
CREATE TABLE dbo.import_session_row
(
    id           BIGINT        NOT NULL IDENTITY(1,1),
    session_id   VARCHAR(50)   NOT NULL,
    row_index    INT           NOT NULL,
    row_data     NVARCHAR(MAX) NOT NULL,
    is_valid     BIT           NOT NULL DEFAULT 0,
    error_detail NVARCHAR(MAX) NULL,
    CONSTRAINT pk_import_session_row PRIMARY KEY (id),
    CONSTRAINT fk_import_session_row FOREIGN KEY (session_id)
        REFERENCES dbo.import_session (session_id)
);

--changeset dev:002-3
CREATE TABLE dbo.shedlock
(
    name       VARCHAR(64)  NOT NULL,
    lock_until DATETIME     NOT NULL,
    locked_at  DATETIME     NOT NULL,
    locked_by  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_shedlock PRIMARY KEY (name)
);