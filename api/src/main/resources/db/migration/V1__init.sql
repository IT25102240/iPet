CREATE TABLE model_version (
  id INT IDENTITY PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  accuracy DECIMAL(5,4) NOT NULL,
  roc_auc DECIMAL(5,4) NOT NULL,
  cat_recall DECIMAL(5,4) NOT NULL,
  threshold DECIMAL(4,3) NOT NULL,
  is_active BIT NOT NULL DEFAULT 1,
  created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);

CREATE UNIQUE INDEX ux_model_version_active
  ON model_version(is_active)
  WHERE is_active = 1;

CREATE TABLE prediction (
  id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID() PRIMARY KEY,
  model_id INT NOT NULL REFERENCES model_version(id),
  created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
  p_dog DECIMAL(6,5) NOT NULL CHECK (p_dog BETWEEN 0 AND 1),
  verdict VARCHAR(10) NOT NULL CHECK (verdict IN ('Cat','Dog','NotSure','NotPet')),
  confidence DECIMAL(6,5) NOT NULL CHECK (confidence BETWEEN 0 AND 1),
  latency_ms INT NOT NULL CHECK (latency_ms >= 0),
  image_sha256 CHAR(64) NOT NULL,
  size_bytes INT NOT NULL CHECK (size_bytes BETWEEN 1 AND 2097152),
  client_hash CHAR(64) NULL,
  feedback_correct BIT NULL,
  feedback_at DATETIME2 NULL,
  CONSTRAINT ck_feedback CHECK (
    (feedback_correct IS NULL AND feedback_at IS NULL)
    OR (feedback_correct IS NOT NULL AND feedback_at IS NOT NULL)
  )
);

CREATE INDEX ix_prediction_created ON prediction(created_at DESC);
CREATE INDEX ix_prediction_verdict ON prediction(verdict);
