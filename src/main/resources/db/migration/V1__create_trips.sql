CREATE TABLE trip (
    id               UUID PRIMARY KEY,
    truck_plate      VARCHAR(20)  NOT NULL,
    truck_rush_only  BOOLEAN      NOT NULL,
    row_capacity     INT          NOT NULL CHECK (row_capacity > 0),
    status           VARCHAR(20)  NOT NULL,
    released_at      TIMESTAMPTZ  NOT NULL,
    delivered_at     TIMESTAMPTZ,
    version          BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE trip_stop (
    trip_id             UUID        NOT NULL REFERENCES trip (id) ON DELETE CASCADE,
    sequence            INT         NOT NULL,
    site_id             VARCHAR(20) NOT NULL,
    status              VARCHAR(20) NOT NULL,
    arrived_at          TIMESTAMPTZ,
    loading_started_at  TIMESTAMPTZ,
    departed_at         TIMESTAMPTZ,
    PRIMARY KEY (trip_id, sequence),
    UNIQUE (trip_id, site_id)
);

CREATE TABLE trip_load_item (
    id            BIGSERIAL PRIMARY KEY,
    trip_id       UUID        NOT NULL REFERENCES trip (id) ON DELETE CASCADE,
    order_number  VARCHAR(40) NOT NULL,
    site_id       VARCHAR(20) NOT NULL,
    uk            INT         NOT NULL CHECK (uk >= 0),
    eur           INT         NOT NULL CHECK (eur >= 0),
    uk_on_top     INT         NOT NULL DEFAULT 0 CHECK (uk_on_top >= 0),
    eur_on_top    INT         NOT NULL DEFAULT 0 CHECK (eur_on_top >= 0)
);

CREATE INDEX idx_trip_load_item_trip ON trip_load_item (trip_id);
CREATE INDEX idx_trip_status ON trip (status);