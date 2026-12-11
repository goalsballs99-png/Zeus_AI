# Architecture

Android client -> authenticated ZEUS API -> AI provider adapters. Store job metadata and credit transactions in PostgreSQL; media in private object storage with expiring links. Never expose provider secrets in clients. Paid requests require authentication, quotas, idempotency, and budget limits. Video/audio jobs use a durable queue and verified callbacks. Initial server exposes only health and capability discovery; generation is deliberately disabled until authentication and billing safeguards exist.

Languages: Russian, Uzbek, English. No UTX integration.
