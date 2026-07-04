## Key Design Decisions
───────────────────────────────────────────────────────────────────────────────────
Decision	                    Reason
───────────────────────────────────────────────────────────────────────────────────

Hexagonal Architecture	        Domain logic isolated from frameworks; swap OpenAI for Ollama without touching business code
────────────────────────────────────────────────────────────────────────────────────
Flyway over Hibernate DDL	    Version-controlled, auditable schema changes; safe for production deployments
───────────────────────────────────────────────────────────────────────────────────
HNSW over IVFFlat	            No training required, better recall, supports incremental inserts
───────────────────────────────────────────────────────────────────────────────────
Cosine distance for embeddings	Text embeddings are direction-sensitive, not magnitude-sensitive
───────────────────────────────────────────────────────────────────────────────────
Multi-stage Docker build	    Minimal production image, no build tools in production
───────────────────────────────────────────────────────────────────────────────────
Non-root Docker user	        Security best practice; limits blast radius of container compromise
───────────────────────────────────────────────────────────────────────────────────
Async logging	                Prevents log I/O from blocking request threads under load
───────────────────────────────────────────────────────────────────────────────────
ArchUnit tests	                Automatically enforces architecture rules, prevents drift
───────────────────────────────────────────────────────────────────────────────────
open-in-view=false	            Prevents connection pool exhaustion under load
───────────────────────────────────────────────────────────────────────────────────
Separate dev/prod profiles	    Environment-specific config without code changes
───────────────────────────────────────────────────────────────────────────────────
