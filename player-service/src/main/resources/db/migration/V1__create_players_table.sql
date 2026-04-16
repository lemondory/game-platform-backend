CREATE TABLE players
(
    id          BIGSERIAL    NOT NULL,
    user_id     BIGINT       NOT NULL,
    nickname    VARCHAR(20)  NOT NULL,
    level       INT          NOT NULL DEFAULT 1,
    experience  INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_players PRIMARY KEY (id),
    CONSTRAINT uq_players_user_id UNIQUE (user_id),
    CONSTRAINT uq_players_nickname UNIQUE (nickname),
    CONSTRAINT chk_players_level CHECK (level >= 1),
    CONSTRAINT chk_players_experience CHECK (experience >= 0)
);

CREATE INDEX idx_players_user_id ON players (user_id);
CREATE INDEX idx_players_level_exp ON players (level DESC, experience DESC);