## 2024-05-24 - Hardcoded Secrets

**Vulnerability:** Found hardcoded database credentials (`POSTGRES_PASSWORD`, `username: vibe`, `password: localdev`) and JWT secrets in `application.yaml`, `docker-compose.yml`, and `ml-service/kafka/music_consumer.py`.
**Learning:** This repo utilizes a pattern where localdev environments might accidentally commit hardcoded secrets that must be overriden via environment variables.
**Prevention:** Always use environment variable fallbacks (e.g. `${DB_PASSWORD:localdev}`) in configuration files and avoid hardcoding secrets in python scripts like `ml-service/kafka/music_consumer.py`. Use `os.environ.get('VAR', 'fallback')` instead.