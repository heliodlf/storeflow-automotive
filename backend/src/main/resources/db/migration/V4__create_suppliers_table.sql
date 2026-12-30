
CREATE TABLE suppliers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    person_type VARCHAR(2) NOT NULL,
    name VARCHAR(150) NOT NULL,
    trade_name VARCHAR(150),

    document VARCHAR(14) UNIQUE,

    email VARCHAR(180),
    phone VARCHAR(20),
    mobile_phone VARCHAR(20),

    zip_code VARCHAR(9),
    street VARCHAR(150),
    number VARCHAR(20),
    complement VARCHAR(100),
    neighborhood VARCHAR(100),
    city VARCHAR(100),
    state CHAR(2),

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_suppliers_person_type
        CHECK (person_type IN ('PF', 'PJ'))
);
