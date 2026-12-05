-- wib users and their identities at the provider (one per sign-in method).
-- See design D5/D6 of the change adiciona-autenticacao-de-usuario.

CREATE TABLE users
(
  id            UUID        NOT NULL,
  email         TEXT        NOT NULL, -- not UNIQUE: it may change at the provider
  name          TEXT,
  created_at    TIMESTAMPTZ NOT NULL,
  last_login_at TIMESTAMPTZ NOT NULL,
  PRIMARY KEY (id)
);

CREATE INDEX users_lower_email_idx ON users (lower(email));

CREATE TABLE identities
(
  id            UUID        NOT NULL,
  user_id       UUID        NOT NULL REFERENCES users (id),
  auth0_sub     TEXT        NOT NULL UNIQUE,
  email         TEXT        NOT NULL,
  created_at    TIMESTAMPTZ NOT NULL,
  last_login_at TIMESTAMPTZ NOT NULL,
  PRIMARY KEY (id)
);

CREATE INDEX identities_user_id_idx ON identities (user_id);
