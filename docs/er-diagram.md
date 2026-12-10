# Diagrama ER

```mermaid
erDiagram
  USERS ||--|| WALLETS : possui
  WALLETS |o--o{ TRANSACTIONS : origem
  WALLETS |o--o{ TRANSACTIONS : destino
  USERS {
    uuid id PK
    varchar name
    varchar email UK
    varchar password_hash
    varchar role
    timestamptz created_at
    timestamptz updated_at
  }
  WALLETS {
    uuid id PK
    uuid user_id FK, UK
    numeric balance
    bigint version
    timestamptz created_at
    timestamptz updated_at
  }
  TRANSACTIONS {
    uuid id PK
    varchar type
    numeric amount
    uuid source_wallet_id FK
    uuid target_wallet_id FK
    varchar description
    timestamptz created_at
  }
```