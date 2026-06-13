## 2024-06-13 - [Hardcoded Database Credentials in Python Script]
**Vulnerability:** Found hardcoded PostgreSQL database credentials (`password: localdev`) directly in `ml-service/kafka/music_consumer.py`.
**Learning:** Hardcoding credentials in source code files exposes sensitive data, even if it's meant for local development. Best practices enforce the use of environment variables with safe fallbacks instead.
**Prevention:** Use `os.environ.get("DB_PASSWORD", "localdev")` for database passwords inside Python scripts, pulling from the environment similar to `docker-compose.yml`.
