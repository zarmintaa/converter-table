--liquibase formatted sql

--changeset dev:001-1
CREATE TABLE dbo.import_schema_config
(
    code        VARCHAR(36)  NOT NULL,
    schema_name VARCHAR(50)  NOT NULL,
    label       VARCHAR(100),
    is_active   BIT          NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT GETDATE(),
    created_by  VARCHAR(100) NOT NULL DEFAULT 'Developer',
    updated_at  DATETIME     NOT NULL DEFAULT GETDATE(),
    updated_by  VARCHAR(100) NOT NULL DEFAULT 'Developer',
    CONSTRAINT pk_import_schema_config PRIMARY KEY (code),
    CONSTRAINT uq_import_schema_config_name UNIQUE (schema_name)
);

--changeset dev:001-2
CREATE TABLE dbo.import_table_config
(
    code        VARCHAR(36)  NOT NULL,
    schema_code VARCHAR(36)  NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    table_name  VARCHAR(100) NOT NULL,
    label       VARCHAR(100),
    is_active   BIT          NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT GETDATE(),
    created_by  VARCHAR(100) NOT NULL DEFAULT 'Developer',
    updated_at  DATETIME     NOT NULL DEFAULT GETDATE(),
    updated_by  VARCHAR(100) NOT NULL DEFAULT 'Developer',
    CONSTRAINT pk_import_table_config PRIMARY KEY (code),
    CONSTRAINT fk_table_config_schema FOREIGN KEY (schema_code)
        REFERENCES dbo.import_schema_config (code),
    CONSTRAINT uq_table_config_schema_table UNIQUE (schema_code, table_name)
);

--changeset dev:001-3
CREATE TABLE dbo.import_column_config
(
    code          VARCHAR(36)  NOT NULL,
    table_code    VARCHAR(36)  NOT NULL,
    column_name   VARCHAR(100) NOT NULL,
    label         VARCHAR(100),
    data_type     VARCHAR(20)  NOT NULL,
    is_required   BIT          NOT NULL DEFAULT 0,
    max_length    INT,
    is_unique     BIT                   DEFAULT 0,
    date_format   VARCHAR(50),
    display_order INT,
    created_at    DATETIME     NOT NULL DEFAULT GETDATE(),
    created_by    VARCHAR(100) NOT NULL DEFAULT 'Developer',
    updated_at    DATETIME     NOT NULL DEFAULT GETDATE(),
    updated_by    VARCHAR(100) NOT NULL DEFAULT 'Developer',
    CONSTRAINT pk_import_column_config PRIMARY KEY (code),
    CONSTRAINT fk_column_config_table FOREIGN KEY (table_code)
        REFERENCES dbo.import_table_config (code)
);